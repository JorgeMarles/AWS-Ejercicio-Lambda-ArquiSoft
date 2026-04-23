package main

import (
	"context"
	"fmt"

	"mylambda-go/operations"

	"github.com/aws/aws-lambda-go/lambda"
)

type MyEvent struct {
	NumA float64 `json:"a"`
	NumB float64 `json:"b"`
	Oper string  `json:"op"`
}

type MyResponse struct {
	Message string `json:"message"`
	Success bool   `json:"success"`
}

var operaciones = map[string]operations.Operation{
	"sumar":       operations.SumOperation{},
	"restar":      operations.SubstractionOperation{},
	"multiplicar": operations.MultiplicationOperation{},
	"dividir":     operations.DivisionOperation{},
	"elevar":      operations.ExponentiationOperation{},
}

func Handler(ctx context.Context, event MyEvent) (MyResponse, error) {
	a, b, op := event.NumA, event.NumB, event.Oper

	operation, exists := operaciones[op]

	if !exists {
		return MyResponse{Success: false}, fmt.Errorf("Operación %s no soportada", op)
	}

	resultado, err := operation.F(a, b)

	if err != nil {
		return MyResponse{Success: false}, err
	}

	return MyResponse{
		Message: fmt.Sprintf("El resultado es %v", resultado),
		Success: true,
	}, nil
}

func main() {
	// lambda.Start Inicia la ejecución y queda a la espera de eventos
	lambda.Start(Handler)
}
