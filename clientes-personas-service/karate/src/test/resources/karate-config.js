function fn() {
    return {
        clientesUrl: karate.properties['clientes.url'] || 'http://localhost:8081'
    };
}
