@echo off
if not exist out mkdir out
dir /s /b src\*.java > out\fontes.txt
javac -encoding UTF-8 -cp lib\* -d out @out\fontes.txt || exit /b 1
java -cp "out;lib\*" estoque.Main
