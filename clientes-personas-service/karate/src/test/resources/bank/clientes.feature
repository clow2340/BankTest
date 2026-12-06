Feature: API de Clientes

Scenario: Crear, consultar y desactivar un cliente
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

    Given url clientesUrl
    And path 'clientes', clienteId
    When method get
    Then status 200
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
