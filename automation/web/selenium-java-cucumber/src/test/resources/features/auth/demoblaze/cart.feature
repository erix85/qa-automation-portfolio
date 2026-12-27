@cart
Feature: Flujo de carrito de compras en DemoBlaze
  Como cliente autenticado
  Quiero poder agregar productos al carrito y comprar
  Para completar mi compra

  Background:
    Given que el usuario está en la página principal de DemoBlaze
    When hace click en el enlace "Log in"
    And el usuario "validUser" inicia sesión con sus credenciales

  @smoke @positive
  Scenario: Agregar producto al carrito
    When selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And va al carrito
    Then el carrito deberia mostrar 1 productos
    And el carrito deberia contener el producto "Samsung galaxy s6"

  @positive
  Scenario: Agregar mismo producto dos veces y validar contador
    When selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And vuelve a la pagina principal
    And selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And va al carrito
    Then el carrito deberia mostrar 2 productos

  @smoke @positive
  Scenario: Eliminar producto del carrito
    When selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And vuelve a la pagina principal
    And selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And va al carrito
    Then el carrito deberia mostrar 2 productos
    When elimina el primer producto del carrito
    Then el carrito deberia mostrar 1 productos

  @smoke @positive @e2e
  Scenario: Flujo completo de compra
    When selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And vuelve a la pagina principal
    And selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And va al carrito
    Then el carrito deberia mostrar 2 productos
    When elimina el primer producto del carrito
    Then el carrito deberia mostrar 1 productos
    When hace click en Place Order
    And completa el formulario de compra con datos de "validUser"
    And confirma la compra
    Then deberia ver el mensaje de confirmacion "Thank you for your purchase!"