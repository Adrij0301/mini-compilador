# Compilador Léxico, Sintáctico y Semántico

Aplicación desarrollada en **Java** para analizar programas escritos en un lenguaje simple personalizado.

El compilador realiza análisis léxico, sintáctico y semántico, identifica los tokens encontrados, detecta errores, valida las estructuras del lenguaje y genera código ensamblador en la misma carptea del proyecto `COD_OBJ.asm`.

## Vista previa

La interfaz principal permite escribir código manualmente o seleccionar uno de los ejemplos disponibles. También muestra la tabla de tokens y el resultado del análisis realizado.

<p align="center">
  <img src="src/img/CapApp.png" alt="Interfaz principal del compilador" width="90%">
</p>

## Funcionamiento general

Se debe ingresar un codigo de programa dentro del editor de código o seleccionar un ejemplo desde la lista que se encuenetra en la interfaz.

Después puede ejecutar dos tipos de análisis:

- **Analizador léxico:** identifica y clasifica cada elemento del código.
- **Analizador sintáctico:** comprueba la estructura del programa y realiza las validaciones semánticas.

Cuando el programa es correcto, el compilador genera automáticamente el archivo:

```text
COD_OBJ.asm
```

Este archivo contiene el código ensamblador generado a partir del programa analizado.

## Funcionalidades

### Editor de código

- Escritura y edición de codigo.
- Numeración de líneas.
- Identificación visual de palabras reservadas, variables, números, cadenas, operadores y símbolos.
- Marcado especial para errores léxicos.

### Ejemplos de código

El compilador incluye una lista de programas que pueden cargarse automáticamente dentro del editor clasificado como códigos aceptados o códigos con errores.

### Análisis léxico

- Lectura del código de izquierda a derecha.
- Separación del programa en tokens.
- Identificación del lexema correspondiente.
- Registro de la línea donde aparece cada elemento.
- Registro de la columna donde se encuentran los errores.
- Detección de símbolos no reconocidos.
- Detección de cadenas sin cerrar.
- Detección de comentarios sin cerrar.
- Detención del proceso cuando se encuentra un error léxico.

### Análisis sintáctico

- Validación de la estructura completa del programa.
- Comprobación de la declaración de la clase.
- Comprobación del método principal `ICO`.
- Validación de llaves, paréntesis y puntos y coma.
- Reconocimiento de declaraciones de variables.
- Reconocimiento de asignaciones.
- Reconocimiento de instrucciones de impresión.
- Reconocimiento de condiciones `if`.
- Reconocimiento de bloques `else`.
- Reconocimiento de bloques anidados.
- Validación de expresiones aritméticas.
- Aplicación de prioridad entre operaciones.
- Reconocimiento de números negativos.
- Se presenta de manera ordenada de desplazamientos y reducciones.
- Detención exacta en el primer error encontrado.
- Indicación de línea, columna, símbolo, elemento esperado y detalle del error.

### Análisis semántico

- Registro interno de las variables declaradas.
- Validación del tipo de cada variable.
- Comprobación de asignaciones entre tipos compatibles.
- Detección de variables utilizadas sin haber sido declaradas.
- Detección de variables declaradas más de una vez.
- Detección de operaciones inválidas entre números y cadenas.
- Detección de divisiones entre cero.
- Validación de comparaciones relacionales.
- Validación de condiciones que deben producir un resultado booleano.
- Generación de advertencias para variables utilizadas sin una asignación explícita.

## Tecnologías utilizadas

- **Java 11**
- **Apache NetBeans**
- **FlatLaf 2.2**
- **CompilerTools 2.3.7**
- **JFlex 1.8.2**
- **Lenguaje ensamblador**

## Instalación y ejecución

### Requisitos

Tener instalado

- **Java JDK 11** o una versión compatible
- **Apache NetBeans**.

El repositorio ya contiene las bibliotecas utilizadas por el proyecto:

```text
lib/compilerTools-2.3.7.jar
lib/flatlaf-2.2.jar
lib/jflex-full-1.8.2.jar
```

## Descargar el proyecto

Antes de descargar el proyecto recomiendo crear una carpeta llamada **Compilador**, despues puedes descargar el repositorio como ZIP desde GitHub o clonarlo directamente en la carpeta con Git:

```bash
git clone URL_
```

## Abrir el proyecto en NetBeans

- Abre **Apache NetBeans**.
- Selecciona `File`.
- Selecciona `Open Project`.
- Busca la carpeta:

```text
Compilador
```

- Selecciona la carpeta que contiene `build.xml`.
- Presiona `Open Project`.

La clase principal es:

```text
compilador.Compilador
```

En caso de que Netbeans no reconozca las librerias o esten rotas, ingresalas manualmente:

- Haz clic derecho sobre el proyecto.
- Selecciona `Properties`.
- Entra a `Libraries`.
- Selecciona `Add JAR/Folder`.
- Agrega:

```text
lib/compilerTools-2.3.7.jar
lib/flatlaf-2.2.jar
lib/jflex-full-1.8.2.jar
```

## Documentación

- [Estructura básica del lenguaje](ESTRUCTURA.md)
- [Guía de la gramática y análisis sintáctico](GUIA_SINTACTICA.md)
