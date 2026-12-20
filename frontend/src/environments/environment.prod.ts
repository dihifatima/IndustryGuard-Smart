export const environment = {
    production: true,
    equipmentApiUrl: 'http://localhost:9000/api',
    telemetryApiUrl: 'http://localhost:9000/api',
    anomalyApiUrl: 'http://localhost:9000/api',
    userApiUrl: 'http://localhost:9000/api',
    keycloak: {
        url: 'http://localhost:8081',
        realm: 'industryguard-realm',
        clientId: 'industryguard-frontend'
    }
};
