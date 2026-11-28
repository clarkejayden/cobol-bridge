MODEL ?= granite4:micro
ATTEMPTS ?= 3

.PHONY: help doctor install test lint typecheck check demo eval eval-batch report

help:
	@echo "make doctor     check toolchain, Ollama and model"
	@echo "make test       run unit tests (no Ollama needed)"
	@echo "make check      lint + typecheck + tests"
	@echo "make demo       translate and verify one corpus program"
	@echo "make eval       evaluate the whole corpus (MODEL=$(MODEL))"
	@echo "make eval-batch evaluate the file-based batch corpus (MODEL=$(MODEL))"
	@echo "make report     write results/report.md and results/report.html"

doctor:
	@scripts/doctor.sh $(MODEL)

install:
	uv sync

test:
	uv run pytest -q

lint:
	uv run ruff check .
	uv run ruff format --check .

typecheck:
	uv run mypy

check: lint typecheck test

demo:
	uv run cobol-bridge translate corpus/INTEREST.cbl --model $(MODEL)

eval:
	uv run cobol-bridge eval corpus --model $(MODEL) --max-attempts $(ATTEMPTS)

eval-batch:
	uv run cobol-bridge eval corpus/batch --model $(MODEL) --max-attempts $(ATTEMPTS)

report:
	uv run cobol-bridge report > /dev/null
