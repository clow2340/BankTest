Feature: Integración de Clientes y Cuentas mediante RabbitMQ

Scenario: Abrir una cuenta para un cliente recién proyectado
    * def uuid = java.util.UUID.randomUUID().toString()
    * def cliente =
    """
    { nombre: 'Cliente Karate', genero: 'Femenino', edad: 30,
      identificacion: '#(uuid)', direccion: 'Calle Demo',
      telefono: '3000000000', contrasena: 'DemoKarate2026!' }
    """

    Given url clientesUrl
    And path 'clientes'
    And request cliente
    When method post
    Then status 201
    And match response contains { clienteId: '#number', estado: true }
    And match response.contrasenaHash == '#notpresent'
    * def clienteId = response.clienteId
    * def numero = 'KT-' + uuid
    * configure retry = { count: 30, interval: 1000 }

    # Consultar el reporte hasta que el consumidor haya aplicado la proyección.
    Given url cuentasUrl
    And path 'reportes'
    And params { clienteId: '#(clienteId)', fechaInicio: '2000-01-01', fechaFin: '2099-12-31' }
    And retry until responseStatus != 404
    When method get
    Then status 200
    And match response.nombre == 'Cliente Karate'

    Given url cuentasUrl
    And path 'cuentas'
    And request { numeroCuenta: '#(numero)', tipoCuenta: 'AHORROS', saldoInicial: 100, clienteId: '#(clienteId)' }
    When method post
    Then status 201
    And match response.clienteId == clienteId

    Given url clientesUrl
    And path 'clientes', clienteId
    When method delete
    Then status 204

    Given url clientesUrl
    And path 'clientes', clienteId
    When method get
    Then status 200
    And match response.estado == false
