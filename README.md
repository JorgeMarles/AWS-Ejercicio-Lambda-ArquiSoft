# Proyecto: Cliente Java y AWS Lambda en Go

Este repositorio contiene un proyecto dividido en dos componentes principales:
1. **AWS Lambda en Go (`golang-function/`)**: Una función serverless implementada en Go y gestionada mediante AWS SAM (Serverless Application Model). Soporta diversas operaciones matemáticas (sumar, restar, multiplicar, dividir, elevar).
2. **Cliente Java (`java-client/`)**: Una aplicación por consola en Java (versión 19) que utiliza el AWS SDK v2 para invocar remotamente la función Lambda. 

## 1. Configuración del perfil de AWS (Cliente Local)

El cliente de Java está configurado para utilizar un perfil específico de AWS llamado `cliente-lambda-java` y se conectará por defecto a la región `us-east-2`.

### Paso 1: Instalar AWS CLI
Si aún no tienes AWS CLI instalado, descárgalo e instálalo desde [AWS Command Line Interface](https://aws.amazon.com/es/cli/).

### Paso 2: Configurar las credenciales
Abre una terminal y ejecuta el siguiente comando asociándolo al perfil específico requerido por el código:

```bash
aws configure --profile cliente-lambda-java
```

El CLI solicitará la siguiente información de tu usuario IAM (que debe tener permisos de `lambda:InvokeFunction`):
* **AWS Access Key ID**: Ingresa tu Access Key.
* **AWS Secret Access Key**: Ingresa tu Secret Key.
* **Default region name**: Ingresa `us-east-2` (o la región donde despliegues tu lambda, asegurándote de cambiarla también en `Main.java`).
* **Default output format**: `json`

Alternativamente, puedes editar manualmente tus archivos en `~/.aws/credentials` (o `%USERPROFILE%\.aws\credentials` en Windows):
```ini
[cliente-lambda-java]
aws_access_key_id = TU_ACCES_KEY
aws_secret_access_key = TU_SECRET_KEY
```

## 2. Cómo desplegar la función Lambda (Go)

La carpeta `golang-function` contiene la infraestructura y código de la Lambda. 

### Prerrequisitos
- Tener instalado [AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/install-sam-cli.html).
- Tener instalado **Go** (1.x).
- Docker (opcional, pero recomendado si necesitas hacer builds aisladas).

### Proceso de despliegue
1. Abre una terminal y dirígete a la carpeta de la lambda:
   ```bash
   cd golang-function
   ```

2. Compila el proyecto con SAM:
   ```bash
   sam build
   ```

3. Despliega la infraestructura en tu cuenta de AWS:
   ```bash
   sam deploy --guided
   ```
   *Durante el proceso guiado, te pedirá el nombre del stack (ej. `myLambdaStack`), la región (preferiblemente `us-east-2`), confirmar despliegues y guardar estas configuraciones en el `samconfig.toml`.*

> **Nota Importante:** El código en Java (`Main.java`) invoca una lambda llamada exactamente `"myLambda1"`. Si al desplegar con SAM el nombre del recurso cambia (SAM suele añadir hashes al nombre), asegúrate de ir a la consola de AWS, ver el nombre real de tu función Lambda desplegada, y actualizar la variable `functionName` en `Main.java`.

## 3. Ejecución del Cliente Java

Una vez la lambda se haya desplegado y el perfil esté configurado:

1. Ve a la carpeta del cliente Java:
   ```bash
   cd java-client
   ```
2. Compila las dependencias usando Maven:
   ```bash
   mvn clean install
   ```
3. Ejecuta la clase `Main.java` desde tu IDE favorito preconfigurado o a través de comandos Maven. 
   La aplicación te pedirá ingresar por consola dos números y el tipo de operación:
   ```text
   Invocador local de AWS Lambda: myLambda1
   Introduce el primer número: 5
   Introduce el segundo número: 3
   Introduce la operación (sumar|restar|multiplicar|dividir|elevar): multiplicar
   ```
   Mostrará el JSON de payload enviado y la respuesta extraída de AWS interactuando con tu API remota.

## Información Extra y Recomendaciones

* **Permisos IAM mínimos:** Para que tu perfil `cliente-lambda-java` funcione, asegúrate de que el usuario IAM configurado tenga asignada una política que incluya por lo menos la acción `lambda:InvokeFunction` enfocada al ARN o de forma genérica sobre las lambdas de la región.
* **Eliminar recursos (Limpieza):** Para no incurrir en gastos pasivos, aunque Lambda cobra por petición, cuando termines tus pruebas puedes eliminar la función ejecutando `sam delete` dentro de la carpeta `golang-function`.
* **Modificar la Región:** Si decides desplegar tu Lambda en otra región, recuerda modificar el valor `Region.US_EAST_2` del archivo `java-client/src/main/java/com/marles/Main.java`.
