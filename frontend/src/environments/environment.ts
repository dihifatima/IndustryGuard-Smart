export const environment = {
    production: false,
    equipmentApiUrl: 'http://localhost:9000/api',
    telemetryApiUrl: 'http://localhost:9000/api',
    anomalyApiUrl: 'http://localhost:9000/api',
    userApiUrl: 'http://localhost:9000/api',
    aiApiUrl: 'http://localhost:9000/ai',
    keycloak: {
        url: 'http://localhost:8081',
        realm: 'industryguard-realm',
        clientId: 'industryguard-frontend'
    }
};
