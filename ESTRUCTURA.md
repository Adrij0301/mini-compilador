# Estructura básica del lenguaje

Esta guía explica cómo escribir programas válidos para el compilador JAOC.

El lenguaje está diseñado con una sintaxis sencilla basada en clases, variables, expresiones, condiciones y una instrucción de salida llamada `Pantalla`.

## Reglas generales

- Todo programa debe estar contenido dentro de una clase.
- Debe existir un método principal llamado exactamente `ICO`.
- Los identificadores deben comenzar con una letra minúscula.
- Los identificadores pueden contener letras minúsculas y números.
- Las instrucciones deben terminar con punto y coma `;`.
- Las cadenas de texto deben escribirse entre comillas dobles.
- Las llaves `{ }` delimitan clases y bloques de instrucciones.
- Los paréntesis `( )` agrupan expresiones y condiciones.
- El modificador `public` es opcional.
- El analizador distingue entre mayúsculas y minúsculas.

Ejemplos de identificadores válidos:

```java
edad
numero1
resultado
nombreusuario
```

Ejemplos de identificadores no válidos:

```java
Edad
1numero
nombre_usuario
```

## Palabras reconocidas

El lenguaje utiliza las siguientes palabras principales:

| Palabra    | Función                                                 |
| ---------- | ------------------------------------------------------- |
| `class`    | Declara una clase.                                      |
| `public`   | Modificador opcional para clases y el método principal. |
| `void`     | Indica que el método principal no devuelve un valor.    |
| `ICO`      | Nombre obligatorio del método principal.                |
| `int`      | Declara una variable entera.                            |
| `string`   | Declara una variable de texto.                          |
| `if`       | Inicia una condición.                                   |
| `else`     | Define el bloque alternativo de una condición.          |
| `Pantalla` | Muestra información como salida del programa.           |

## Estructura básica del lenguaje

Todos los programas deben estar contenidos dentro de una clase y tener un método principal llamado `ICO`.

```java
class programa {
    void ICO() {
        Pantalla("Hola mundo");
    }
}
```

Se puede utilizar el modificador `public`.

```java
public class programa {
    public void ICO() {
        Pantalla("Hola mundo");
    }
}
```

El nombre del método principal debe escribirse exactamente como:

```java
void ICO()
```

Las siguientes formas no son válidas:

```java
void ico()
```

```java
void principal()
```

```java
int ICO()
```

## Variables de clase y variables locales

Se pueden declarar variables directamente dentro de la clase, antes del método `ICO`.

```java
class programa {
    int limite = 20;
    string titulo = "Resultado";

    void ICO() {
        Pantalla(titulo);
    }
}
```

También pueden declararse variables dentro del método principal.

```java
class programa {
    void ICO() {
        int edad = 18;
        string nombre = "Adrian";
    }
}
```

## Tipos de datos

El lenguaje admite los siguientes tipos:

### Enteros

Las variables `int` almacenan números enteros positivos, negativos o cero.

```java
int edad = 18;
int resultado;
int temperatura = -5;
```

Cuando una variable entera se declara sin valor inicial, su valor predeterminado es `0`.

### Cadenas de texto

Las variables `string` almacenan texto.

```java
string nombre = "Adrian";
string mensaje;
```

Cuando una variable de texto se declara sin valor inicial, su valor predeterminado es una cadena vacía.

## Declaraciones

Una variable puede declararse sin asignarle un valor explícito.

```java
int numero;
string texto;
```

También puede declararse y recibir un valor en la misma instrucción.

```java
int numero = 10;
string texto = "Hola";
```

No se puede declarar dos veces una variable con el mismo nombre.

Código incorrecto:

```java
int edad = 18;
int edad = 20;
```

## Asignaciones

Las variables pueden recibir un valor durante su declaración.

```java
int numero = 10;
```

También pueden recibir un nuevo valor después de ser declaradas.

```java
int numero;
numero = 10;
numero = numero + 5;
```

El valor asignado debe coincidir con el tipo de la variable.

Código correcto:

```java
int edad = 18;
string nombre = "Adrian";
```

Código incorrecto:

```java
int edad = "dieciocho";
string nombre = 20;
```

## Operaciones aritméticas

El compilador reconoce los siguientes operadores:

- Suma: `+`
- Resta: `-`
- Multiplicación: `*`
- División: `/`

Ejemplo:

```java
resultado = (numero1 + numero2) * 2;
```

La multiplicación y la división tienen prioridad sobre la suma y la resta.

```java
resultado = 5 + 3 * 2;
```

La operación anterior equivale a:

```java
resultado = 5 + (3 * 2);
```

Los paréntesis permiten modificar el orden de evaluación.

```java
resultado = (5 + 3) * 2;
```

## Números negativos

El operador `-` puede utilizarse delante de un número o una expresión entera.

```java
int temperatura = -5;
int resultado = -10 + 3;
```

También puede utilizarse con una variable entera.

```java
int numero = 8;
int contrario = -numero;
```

## División entre cero

El compilador detecta una división entre cero cuando puede determinar el valor del divisor durante el análisis.

Código incorrecto:

```java
int resultado = 20 / 0;
```

## Operadores relacionales

Las condiciones pueden utilizar:

- Mayor que: `>`
- Menor que: `<`
- Mayor o igual que: `>=`
- Menor o igual que: `<=`
- Igual que: `==`
- Diferente de: `!=`

Ejemplo:

```java
if (edad >= 18) {
    Pantalla("Es mayor de edad");
}
```

Los operadores `>`, `<`, `>=` y `<=` requieren valores enteros.

Los operadores `==` y `!=` comparan valores del mismo tipo.

## Condiciones

El lenguaje permite utilizar condiciones `if`.

```java
if (calificacion >= 6) {
    Pantalla("Materia aprobada");
}
```

También permite agregar un bloque `else`.

```java
if (calificacion >= 6) {
    Pantalla("Materia aprobada");
} else {
    Pantalla("Materia reprobada");
}
```

La condición debe contener una comparación válida.

Código correcto:

```java
if (numero != 0) {
    Pantalla("El numero es diferente de cero");
}
```

Código incorrecto:

```java
if (numero) {
    Pantalla(numero);
}
```

## Bloques anidados

Se pueden colocar bloques dentro de otros bloques.

```java
class programa {
    void ICO() {
        int numero = 20;

        {
            Pantalla("Inicio del bloque");

            if (numero > 10) {
                Pantalla("El numero es mayor que diez");
            }
        }
    }
}
```

Cada llave de apertura `{` debe tener su correspondiente llave de cierre `}`.

## Impresión en pantalla

La instrucción `Pantalla` representa la salida de información del programa.

```java
Pantalla("Hola mundo");
Pantalla(numero);
Pantalla("Resultado: " + resultado);
```

Permite mostrar:

- Cadenas de texto.
- Números.
- Variables.
- Operaciones.
- Concatenaciones.

Toda instrucción `Pantalla` debe terminar con punto y coma.

## Cadenas y concatenación

Las cadenas se escriben entre comillas dobles.

```java
string nombre = "Jaime Adrian";
```

El operador `+` permite concatenar cadenas con otras cadenas, variables o números.

```java
Pantalla("Nombre: " + nombre);
Pantalla("Resultado: " + resultado);
```

También se pueden guardar concatenaciones en variables de texto.

```java
string nombre = "Adrian";
string mensaje = "Hola " + nombre;
```

Los operadores `-`, `*` y `/` no pueden utilizarse con cadenas.

Código incorrecto:

```java
string nombre = "Adrian";
int resultado = nombre * 2;
```

## Comentarios

El analizador acepta comentarios de una línea.

```java
// Comentario de una línea
```

También acepta comentarios de varias líneas.

```java
/*
Comentario de
varias líneas
*/
```

Los comentarios son ignorados durante el análisis del programa.

Un comentario de varias líneas debe cerrarse con `*/`.

## Sentencia vacía

El lenguaje permite utilizar un punto y coma como una instrucción vacía.

```java
;
```

Esta instrucción es válida, pero no realiza ninguna operación.

## Programa completo de ejemplo

```java
public class demostracion {
    int limite = 20;
    string encabezado = "Resultado del programa";

    public void ICO() {
        int numero1 = 8;
        int numero2 = 4;
        int resultado;
        string usuario = "Prueba";

        resultado = numero1 + numero2 * 3;

        Pantalla(encabezado);
        Pantalla("Usuario: " + usuario);
        Pantalla("Resultado: " + resultado);

        if (resultado >= limite) {
            Pantalla("El resultado alcanzo el limite");
        } else {
            Pantalla("El resultado no alcanzo el limite");
        }
    }
}
```

## Errores detectados

### Error léxico

Se produce cuando el código contiene un símbolo que no pertenece al lenguaje.

```java
resultado = numero @ 2;
```

También puede producirse por una cadena o comentario sin cerrar.

```java
string mensaje = "Hola;
```

### Error sintáctico

Se produce cuando la estructura del programa está incompleta o escrita incorrectamente.

```java
int edad = 18
```

En este caso falta el punto y coma.

También se produce cuando falta una llave, un paréntesis o una parte obligatoria del programa.

```java
class programa {
    void ICO() {
        Pantalla("Hola");
}
```

### Error semántico

Se produce cuando la estructura es correcta, pero la operación no tiene sentido dentro del lenguaje.

Variable no declarada:

```java
resultado = variableNoDeclarada + 5;
```

Tipos incompatibles:

```java
int edad = "dieciocho";
```

Operación incorrecta:

```java
string nombre = "Adrian";
int resultado = nombre * 2;
```

División entre cero:

```java
int resultado = 20 / 0;
```

Variable duplicada:

```java
int edad = 18;
int edad = 20;
```
