function fn() {
    return {
        clientesUrl: karate.properties['clientes.url'] || 'http://localhost:8081',
        cuentasUrl: karate.properties['cuentas.url'] || 'http://localhost:8082',
        titularDemoId: Number(karate.properties['titular.demo.id'] || 1)
    };
}
