import json, shutil

OUT = ROOT / 'export_models'
OUT.mkdir(parents=True, exist_ok=True)
ds = DS_PAR_TAG['forda']
rows = Journal('forda_final').rows
meta = {'dataset': 'FordA', 'length': int(ds['W']), 'classes': ['classe -1', 'classe +1'], 'models': {}}

for name, variante in {'cnn1d': 'CNN1D', 'tcn': 'TCN'}.items():
    # Meilleure graine choisie sur la VALIDATION (jamais sur le test)
    row = max((r for r in rows if r['variante'] == variante), key=lambda r: r['val_f1'])
    assert not row.get('aux'), f"{variante} utilise une entrée auxiliaire, non gérée par le service"
    keras.backend.clear_session()
    model = construire_modele(row['arch'], ds['W'], ds['n_classes'], row['hp'])
    model.load_weights(row['ckpt'])
    model.save(OUT / f'forda_{name}.keras')
    meta['models'][name] = {'file': f'forda_{name}.keras', 'seed': row['seed'],
                            'val_f1': float(row['val_f1']), 'test_f1_macro': float(row['f1_macro'])}

(OUT / 'metadata.json').write_text(json.dumps(meta, indent=2), encoding='utf-8')
print(meta)
shutil.make_archive(str(ROOT / 'export_models'), 'zip', OUT)
print('À télécharger :', ROOT / 'export_models.zip')
