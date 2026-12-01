JAVAC   = javac
JAVA    = java
OUT     = classes
PKG     = QrCode
SOURCES = $(wildcard *.java)
MAIN    = $(PKG).QrFrame
TEST    = $(PKG).Test

.PHONY: all run test clean

all: $(OUT)/.compiled

$(OUT)/.compiled: $(SOURCES)
	@mkdir -p $(OUT)
	$(JAVAC) -d $(OUT) $(SOURCES)
	@touch $@

run: all
	$(JAVA) -cp $(OUT) $(MAIN)

test: all
	$(JAVA) -cp $(OUT) $(TEST)

clean:
	rm -rf $(OUT)
	rm -f *.class
