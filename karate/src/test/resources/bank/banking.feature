Feature: API bancaria y sincronización de clientes

Scenario: Crear cliente, operar una cuenta y comprobar el reporte y la baja
    * def uuid = java.util.UUID.randomUUID().toString()
    * def numero = 'KT-' + uuid
    * def cliente =
    """
    { nombre: 'Cliente Karate', genero: 'Femenino', edad: 30,
      identificacion: '#(uuid)', direccion: 'Calle Demo',
      telefono: '3000000000', contrasena: 'DemoKarate2026!' }
    """
    * configure retry = { count: 30, interval: 1000 }

    Given url clientesUrl
    And path 'clientes'
    And request cliente
    When method post
    Then status 201
    And match response contains { clienteId: '#number', estado: true }
    And match response.contrasenaHash == '#notpresent'
    * def clienteId = response.clienteId

    Given url clientesUrl
    And path 'clientes', clienteId
    When method get
    Then status 200
    And match response.clienteId == clienteId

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

    Given url cuentasUrl
    And path 'movimientos'
    And request { numeroCuenta: '#(numero)', valor: 30 }
    When method post
    Then status 201
    And match response contains { tipoMovimiento: 'DEPOSITO', saldoDisponible: 130 }

    Given url cuentasUrl
    And path 'movimientos'
    And request { numeroCuenta: '#(numero)', valor: -80 }
    When method post
    Then status 201
    And match response contains { tipoMovimiento: 'RETIRO', saldoDisponible: 50 }
    * def movimientoId = response.id

    Given url cuentasUrl
    And path 'movimientos', movimientoId
    And request { descripcion: 'Retiro Karate' }
    When method patch
    Then status 204

    Given url cuentasUrl
    And path 'movimientos'
    And request { numeroCuenta: '#(numero)', valor: -51 }
    When method post
    Then status 409
    And match response.detail == 'saldo no disponible'

    Given url cuentasUrl
    And path 'reportes'
    And params { clienteId: '#(clienteId)', fechaInicio: '2000-01-01', fechaFin: '2099-12-31' }
    When method get
    Then status 200
    And match response.cuentas == '#[1]'
    And match response.cuentas[0] contains { numeroCuenta: '#(numero)', saldoDisponibleActual: 50 }
    And match response.cuentas[0].movimientos == '#[2]'
    And match response.cuentas[0].movimientos contains deep [{ id: '#(movimientoId)', valor: -80, descripcion: 'Retiro Karate' }]

    Given url clientesUrl
    And path 'clientes', clienteId
    When method delete
    Then status 204

    Given url clientesUrl
    And path 'clientes', clienteId
    When method get
    Then status 200
    And match response.estado == false

Scenario: Rechazar un rango de fechas invertido
    Given url cuentasUrl
    And path 'reportes'
    And params { clienteId: 1, fechaInicio: '2026-12-02', fechaFin: '2026-12-01' }
    When method get
    Then status 400
