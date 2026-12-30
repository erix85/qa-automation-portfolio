@windows
Feature: Manejo de pestañas y ventanas en DemoBlaze
  Como cliente autenticado
  Quiero comprar productos de múltiples categorías usando pestañas y ventanas
  Para demostrar el manejo de múltiples contextos y el flujo completo de compra

  Background:
    Given que existe un usuario nuevo registrado

  @e2e @windows @positive @cart
  Scenario: Compra completa con múltiples categorías y cambio de pestaña
    # Login con el usuario del Background
    When hace click en el enlace "Log in"
    And el usuario recién creado inicia sesión

    # Agregar productos de 3 categorías
    When selecciona la categoría "Phones"
    And selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And vuelve a la pagina principal

    When selecciona la categoría "Laptops"
    And selecciona el producto "Sony vaio i5"
    And agrega el producto al carrito
    And vuelve a la pagina principal

    When selecciona la categoría "Monitors"
    And selecciona el producto "Apple monitor 24"
    And agrega el producto al carrito

    # Verificar carrito en pestaña A
    When va al carrito
    Then el carrito deberia mostrar 3 productos
    And el carrito debería contener los productos "Samsung galaxy s6", "Sony vaio i5", "Apple monitor 24"

    # Abrir pestaña B y hacer checkout
    When abre una nueva pestaña
    And navega a la página principal de DemoBlaze
    And va al carrito
    Then el carrito deberia mostrar 3 productos

    When hace click en Place Order
    And completa el formulario de compra con datos de "validUser"
    And confirma la compra
    Then deberia ver el mensaje de confirmacion "Thank you for your purchase!"
    And hace click en OK del SweetAlert
    And cierra el modal de Place Order
    Then debería estar en la página principal de DemoBlaze

    # Cerrar pestaña B y volver a pestaña A
    When cierra la pestaña actual
    And cambia a la pestaña anterior
    And navega al carrito
    Then el carrito debería estar vacío

  @e2e @windows @positive @cart
  Scenario: Manejo de ventanas con un solo usuario
    # Login en ventana A (el usuario ya fue registrado en el Background)
    When hace click en el enlace "Log in"
    And el usuario recién creado inicia sesión

    # Agregar producto X en ventana A
    When selecciona la categoría "Phones"
    And selecciona el producto "Samsung galaxy s6"
    And agrega el producto al carrito
    And va al carrito
    Then el carrito deberia mostrar 1 productos

    # Abrir ventana B
    When abre una nueva ventana
    And navega a la página principal de DemoBlaze
    And va al carrito
    Then el carrito deberia mostrar 1 productos
    And navega a la página principal de DemoBlaze

    # Agregar producto Y en ventana B
    When selecciona la categoría "Laptops"
    And selecciona el producto "Sony vaio i5"
    And agrega el producto al carrito
    And va al carrito
    Then el carrito deberia mostrar 2 productos

    # Cerrar ventana B (foco en B) y volver a ventana A
    When cierra la ventana actual
    And cambia a la ventana anterior
    And va al carrito
    Then el carrito deberia mostrar 2 productos