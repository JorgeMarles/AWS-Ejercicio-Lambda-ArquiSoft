package com.marles;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.profiles.Profile;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.services.lambda.model.LogType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("Invocador local de AWS Lambda: myLambda1");

        double a = readDouble(in, "Introduce el primer número: ");
        double b = readDouble(in, "Introduce el segundo número: ");
        String op = readOperation(in, "Introduce la operación (sumar|restar|multiplicar|dividir|elevar): ");

        // Construir payload JSON simple
        String payload = String.format("{\"a\": %s, \"b\": %s, \"op\": \"%s\"}", a, b, op);
        System.out.println("Payload a enviar: " + payload);

        // Nombre de la función Lambda
        String functionName = "myLambda1";

        // Region por defecto; cámbiala si tu función está en otra región
        Region region = Region.US_EAST_2;

        // Crear cliente Lambda usando las credenciales/configuración por defecto
        try (LambdaClient client = LambdaClient.builder()
                .region(region)
                .credentialsProvider(ProfileCredentialsProvider.create("cliente-lambda-java"))
                .build()) {

            InvokeRequest req = InvokeRequest.builder()
                    .functionName(functionName)
                    .payload(SdkBytes.fromUtf8String(payload))
                    .logType(LogType.TAIL)
                    .build();

            InvokeResponse resp = client.invoke(req);

            int statusCode = resp.statusCode();
            String functionError = resp.functionError();
            String responsePayload = resp.payload() != null ? new String(resp.payload().asByteArray(), StandardCharsets.UTF_8) : "";

            System.out.println("---- Resultado de la invocación ----");
            System.out.println("StatusCode: " + statusCode);
            System.out.println("FunctionError: " + (functionError == null ? "(ninguna)" : functionError));
            System.out.println("Payload devuelto: " + responsePayload);

            if (resp.logResult() != null) {
                byte[] decoded = Base64.getDecoder().decode(resp.logResult());
                String logs = new String(decoded, StandardCharsets.UTF_8);
                System.out.println("---- Logs (base64 decodificados) ----");
                System.out.println(logs);
            }

        } catch (Exception e) {
            System.err.println("Error al invocar la Lambda: " + e.getMessage());
            e.printStackTrace(System.err);
        }

        in.close();
    }

    private static double readDouble(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException ex) {
                System.out.println("Número no válido, inténtalo de nuevo.");
            }
        }
    }

    private static String readOperation(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String op = in.nextLine().trim().toLowerCase();
            switch (op) {
                case "sumar":
                case "restar":
                case "multiplicar":
                case "dividir":
                case "elevar":
                    return op;
                default:
                    System.out.println("Operación no válida. Usa: sumar, restar, multiplicar, dividir, elevar.");
            }
        }
    }
}