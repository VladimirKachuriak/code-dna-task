# Code-DNA

**Code-DNA** is a command-line tool for generating and comparing **Merkle trees** from JAR or ZIP archives.  
It allows you to analyze structural and content-level changes between two versions of compiled Java artifacts.

---

## Features

- **Build** Merkle trees from JAR/ZIP files
- **Compare** two Merkle trees to detect:
  - Added files
  - Removed files
  - Changed files
  - Similarity percentage
- **Export** trees to JSON format
- Simple and scriptable **CLI interface**

---

## Resources
- [playground](playground/) - folder with sample JAR files and output files
- [ready to use jar](playground/code-dna.jar)


Usage examples:

generate Merkle tree from JAR file to [file_1.json](playground/output/file_1.json): 
```bash
java -jar code-dna.jar build -o output/file_1.json code-dna-1.0-SNAPSHOT.jar
```
[output](playground/output/file_1.json)

Compare two Merkle trees:
```bash
java -jar code-dna.jar compare  output/file_1.json  output/file_2.json
```

![CLI output screensho](images/img.png)

## Potential improvements
- use [ASM](https://asm.ow2.io/) to generate Merkle tree directly from bytecode for more precise structure analysis
- add MinHash/SimHash for approximate similarity detection between bytecode

