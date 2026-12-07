Feature: API de Cuentas y Movimientos

Scenario: Operar una cuenta y comprobar el reporte
    * def numero = 'KT-' + java.util.UUID.randomUUID().toString()
    * def clienteId = titularDemoId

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
    * def cuentasEncontradas = karate.filter(response.cuentas, function(cuenta){ return cuenta.numeroCuenta == numero })
    And match cuentasEncontradas == '#[1]'
    * def cuentaReportada = cuentasEncontradas[0]
    And match cuentaReportada.saldoDisponibleActual == 50
    And match cuentaReportada.movimientos == '#[2]'
    And match cuentaReportada.movimientos contains deep [{ id: '#(movimientoId)', valor: -80, descripcion: 'Retiro Karate' }]

Scenario: Rechazar un rango de fechas invertido
    Given url cuentasUrl
    And path 'reportes'
    And params { clienteId: 1, fechaInicio: '2026-12-02', fechaFin: '2026-12-01' }
    When method get
    Then status 400
