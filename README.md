# Ejercicio 2: Sistema de Autenticación Multi-Factor

## Enunciado
>Sistema de autenticación de usuarios para una aplicación empresarial con diferentes niveles de seguridad: Autenticación Básica (usuario/contraseña), Autenticación con OTP (código de un solo uso) y Autenticación Biométrica. El sistema diferencia entre un intento fallido normal, un dato mal enviado, una operación hecha en el momento equivocado y una cuenta bloqueada. Una contraseña incorrecta no lanza excepción: autenticar() sigue devolviendo false, porque equivocarse de contraseña es un resultado esperado de la operación.

1. Clase AutenticacionBasica (implementa Autenticable y Auditable):
- Atributos PRIVATE: usuario, password, sesionActiva, intentosFallidos, historial (List<String>)
- Constructor que valida mediante setUsuario() y setPassword(), que lanzan IllegalArgumentException (usuario nulo o vacío, contraseña con menos de 8 caracteres)
- Un login exitoso reinicia el contador de fallos y activa la sesión
- Registra todos los intentos (exitosos y fallidos) en el historial
- Después de 3 intentos fallidos, el siguiente llamado a autenticar() lanza CuentaBloqueadaException
- cerrarSesion() lanza IllegalStateException si no hay sesión activa

2. Clase AutenticacionOTP (implementa Autenticable, MultiFactor y Auditable):
- Atributos PRIVATE: usuario, password, codigoOTP, intentosRestantes, sesionActiva, historial, credencialesValidas
- Constructor con las mismas validaciones de usuario y password que la básica
- generarCodigoVerificacion() genera un código aleatorio de 6 dígitos; si no se validaron antes usuario y password, lanza IllegalStateException
- verificarCodigo() lanza IllegalStateException si no hay código generado, IllegalArgumentException si el código no tiene 6 dígitos y CuentaBloqueadaException si ya no quedan intentos
- Permite 3 intentos para el código y registra todos los intentos

3. Clase AutenticacionBiometrica (implementa Autenticable y Auditable):
- Atributos PRIVATE: usuario, huellaDactilar, reconocimientoFacial, sesionActiva, historial
- Constructor y setters que lanzan IllegalArgumentException si el usuario, la huella o el reconocimiento facial son nulos o vacíos
- Simula la verificación biométrica comparando strings, sin contraseña tradicional
- Registra los intentos con nivel de confianza (alta o baja)

4. Clase Main:
- Login básico exitoso y uno fallido con admin / admin123, cerrando la sesión entre ambos
- Login con OTP (generar código y verificarlo)
- Login biométrico con huella
- Historial de intentos de admin
- Prueba de bloqueo con un usuario nuevo (carlos / clave2026): 4 intentos con contraseña incorrecta; el cuarto lanza CuentaBloqueadaException y se captura en el main
- Pruebas de excepciones, cada una en su propio try-catch: contraseña "123", cerrar sesión ya cerrada, verificarCodigo() antes de generar el código, y el código "12a"
- Imprime "Fin del programa"

## Salida deseada:

```text
=== SISTEMA DE AUTENTICACIÓN ===

--- Autenticación Básica ---
Usuario: admin / Password: admin123
✓ Autenticación exitosa
[AUDIT] Intento exitoso: admin - 2026-12-01 10:30:15
Sesión cerrada: admin
Usuario: admin / Password: wrongpass
✗ Autenticación fallida
[AUDIT] Intento fallido: admin - 2026-12-01 10:30:20

--- Autenticación OTP ---
Usuario: juan.gonzalez / Password: secure456
Código OTP generado: 784523
Código enviado por SMS
Ingresando código: 784523
✓ Código verificado correctamente
✓ Autenticación OTP exitosa
[AUDIT] Intento exitoso: juan.gonzalez (OTP) - 2026-12-01 10:31:00

--- Autenticación Biométrica ---
Usuario: maria.lopez
Escaneando huella dactilar...
✓ Huella verificada - Confianza: ALTA
✓ Autenticación biométrica exitosa
[AUDIT] Intento exitoso: maria.lopez (Biométrica/Alta) - 2026-12-01 10:31:30

--- Historial de Usuario: admin ---
[2026-12-01 10:30:15] LOGIN EXITOSO
[2026-12-01 10:30:20] LOGIN FALLIDO

--- Prueba de Bloqueo (usuario: carlos) ---
Intento 1: ✗ Fallido - Intentos restantes: 2
Intento 2: ✗ Fallido - Intentos restantes: 1
Intento 3: ✗ Fallido - Intentos restantes: 0
Intento 4: CUENTA BLOQUEADA (carlos) - Contacte al administrador

--- Pruebas de Excepciones ---
[IllegalArgumentException] La contraseña debe tener al menos 8 caracteres
[IllegalStateException] No existe una sesión activa para cerrar
[IllegalStateException] No se ha generado ningún código OTP
[IllegalArgumentException] El código debe tener 6 dígitos: 12a

Fin del programa
```

## Preguntas de repaso

**a) ¿Por qué una contraseña incorrecta devuelve false y no lanza una excepción?**

Porque si un usuario se equivoca al introducir la constraseña se considera un escenario nomal y esperado, en cambio la excepcion sale cuando ya el escenario es anormla es decir el ususario quiere autenticarse despues de los intentos permitidos

**b) En verificarCodigo() se lanzan IllegalStateException e IllegalArgumentException. Explique con sus palabras la diferencia usando ese método como ejemplo.**

State es para cuando un argumento esta correcto pero el objeto no esta en el momento adecuado, como en le metodo vemos que nos lanzaria el error cuando no se genero ningun codigo aun asi estando bien toda la logica, y Argument es cuando un formato de dato esta mal como el metodo pide que sea exactamente 6 caracteres y alponer algo  no cumpla pues nos da error

**c) Si CuentaBloqueadaException heredara de RuntimeException, ¿qué cambiaría en las interfaces y en el main? ¿Qué se perdería?**

Los throws ya no serían obligatorios en las interfaces, y en el main tampoco haría falta el try-catch al llamar a autenticar. Lo que se perdería es que el compilador ya no me obligaría a decidir qué hacer cuando la cuenta se bloquea por ejemplo avisar al administrado, podría olvidarlo y el error aparecería recién al ejecutar el programa.

**d) ¿Por qué es mejor que el setter lance la excepción y no que tenga un try-catch dentro que imprima el error?**

Si el setter tiene un try catch, el problema se queda atrapado ahí, quien llame al setter no se entera y el programa puede seguir normal, pero el setter solo no sabe cómo tratar el error, entonces puede dejar un objeto inválido o con un atributo en null. En cambio, si el setter lanza la excepción, quien lo llama se entera y puede decidir qué hacer con ese error

## Ejecucion:

<p><img width="579" height="489" alt="image" src="https://github.com/user-attachments/assets/c1836bc0-2094-49f1-96c7-4f5908bcd8d9" />
</p>
<p><img width="424" height="425" alt="image" src="https://github.com/user-attachments/assets/49e1220a-6444-4eea-a08a-7428f2b70bcd" />
</p>
