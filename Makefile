SRC=src
OUT=out 

SOURCE=$(shell find $(SRC) -name "*.java")

compiler:
	mkdir -p $(OUT)
	javac -d $(OUT) $(SOURCE)

run: compiler 
	java -cp $(OUT) Main

clean:
	rm -rf $(OUT)

.PHONY : compiler run clean	
