# Personnel Record Manager

## Project Overview

A desktop record manager that combines employee search, undo history, print queues and Huffman-compressed storage.

## Screenshots

![Personnel Record Manager running locally](preview.png)

## Features

- Compare a name substring search with an exact binary search on sorted records.
- Undo edits and process queued print requests.
- Save compressed records alongside a readable export.

## Technologies Used

Java · Swing · JDK 25

## Installation

Install JDK 25 and open a terminal in the repository root. This application requires a graphical desktop. All dependencies ship with the JDK.

## How to Run Locally

```sh
javac -encoding UTF-8 -d out @sources.txt
java -cp out RoundTrip
java -cp out com.hrms.Main
```

The window opened locally and the round-trip check passed with a synthetic record. Use only locally generated files. The binary format uses Java serialization and the readable copy contains plain text. Avoid commas in fields.

## Project Structure

- `src/com/hrms/gui/` contains the desktop interface.
- `src/com/hrms/algorithms/` implements sorting and lookup.
- `src/com/hrms/file/` handles persistence.
- `tests/RoundTrip.java` checks a save and reload.
- `sources.txt` lists the compilation units.

## Academic Context

MIS 2202 · Data Structures & File Management · Term project. This was a group submission. The public edition omits participant records and submission documents.

## Author

Çağatay Aka · [@Cagatayaka](https://github.com/Cagatayaka)
