package operations

import (
	"errors"
	"fmt"
	"math"
)

type Operation interface {
	F(a, b float64) (float64, error)
}

type SumOperation struct{}

func (so SumOperation) F(a, b float64) (float64, error) {
	return a + b, nil
}

type SubstractionOperation struct{}

func (sbo SubstractionOperation) F(a, b float64) (float64, error) {
	return a - b, nil
}

type MultiplicationOperation struct{}

func (mo MultiplicationOperation) F(a, b float64) (float64, error) {
	return a * b, nil
}

type DivisionOperation struct{}

func (do DivisionOperation) F(a, b float64) (float64, error) {
	if b == 0 {
		return 0, fmt.Errorf("No se puede realizar divisón por 0 (Se intentó dividir %v/%v)", a, b)
	}
	return a / b, nil
}

type ExponentiationOperation struct{}

func (eo ExponentiationOperation) F(a, b float64) (float64, error) {
	if a == 0 && b == 0 {
		return 0, errors.New("No se puede elevar 0 a la 0 potencia")
	}

	return math.Pow(a, b), nil
}
