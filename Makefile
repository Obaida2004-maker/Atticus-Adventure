SRC=src
OUT=out 

SOURCE=$(shell find $(SRC) -name "*.java")

compiler:
	mkdir -p $(OUT)
	javac -d $(OUT) $(SOURCE)

run: compiler 
	java -cp $(OUT) Main

run-gui: compiler
	java -cp $(OUT) MainGraphique

clean:
	rm -rf $(OUT)

.PHONY : compiler run run-gui clean
