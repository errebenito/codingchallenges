# cc-wc

cc-wc is a clone of the wc command line tool written in Java.

## Usage

To count the bytes of a file:
```bash
java -jar cc-wc-*.jar -c path/to/the/file.txt
```

To count the lines of a file:
```bash
java -jar cc-wc-*.jar -l path/to/the/file.txt
```

To count the words of a file:
```bash
java -jar cc-wc-*.jar -w path/to/the/file.txt
```

To count the characters of a file:
```bash
java -jar cc-wc-*.jar -m path/to/the/file.txt
```

To count from standard input:
```bash
cat path/to/the/file.txt | java -jar cc-wc-*.jar -c -w -l -m
```

Regardless of the arguments passed in the above examples, both reading from a file and from standard input support zero or more of the following flags: `-c`, `-w`, `-l` and `-m`. Not passing any flags defaults to the same behaviour as passing `-c -w -l`. Passing any number of unsupported flags causes an error message to be sent to standard output indicating that the first such flag is not valid.

## License

[GPL v3 or later](https://www.gnu.org/licenses/gpl-3.0.en.html#license-text)