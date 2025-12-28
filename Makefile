.PHONY: verify clean build test

# Default target
verify:
	@echo "Running ReflectAI release gate verification..."
	@bash scripts/verify.sh

# Individual targets for development
clean:
	./gradlew clean

build:
	./gradlew assembleDebug

test:
	./gradlew test

# Quick check without clean
quick:
	./gradlew assembleDebug test
	@if [ -d "app/src/main/python" ]; then cd app/src/main/python && python3 -m pytest; fi

# Help target
help:
	@echo "ReflectAI Build Targets:"
	@echo "  make verify    - Run full release gate (clean + build + all tests)"
	@echo "  make quick     - Fast check (no clean)"
	@echo "  make clean     - Clean build artifacts"
	@echo "  make build     - Build debug APK"
	@echo "  make test      - Run unit tests only"
