JAVAC   = javac
JAVA    = java
OUT     = classes
PKG     = QrCode
SOURCES = $(wildcard *.java)
MAIN    = $(PKG).Test

.PHONY: all run clean

all: $(OUT)/.compiled

$(OUT)/.compiled: $(SOURCES)
	@mkdir -p $(OUT)
	$(JAVAC) -d $(OUT) $(SOURCES)
	@touch $@

run: all
	$(JAVA) -cp $(OUT) $(MAIN)

clean:
	rm -rf $(OUT)
	rm -f *.class
