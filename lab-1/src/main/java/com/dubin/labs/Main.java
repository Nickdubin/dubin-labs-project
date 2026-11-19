package com.dubin.labs;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Objects;

public class Main {

    public static void main() throws IOException, URISyntaxException, NoSuchElementException {
        testSort();
        testCharacterCreation();
        testCharacterUpdate();
        testCharacterDeletion();
    }

    public static void sortCharacters(ArrayList<Character> characters) {
        characters.sort(new CharacterComparator());
        int id = 1;
        for (Character character : characters) {
            character.setId(id);
            ++id;
        }
    }

    public static void testSort() throws IOException, URISyntaxException {
        Path csvInputFile = Path.of(Objects.requireNonNull(Main.class.getResource("/characters.csv")).toURI());
        Path csvOutputFile = Path.of("characters_sorted_by_name.csv");

        CsvReadWriteService service = new CsvReadWriteService();
        ArrayList<Character> characters = service.readCharacters(csvInputFile);

        sortCharacters(characters);

        service.writeCharacters(csvOutputFile, characters);

        System.out.println("Characters sorted by name were written to " + csvOutputFile.toAbsolutePath());
    }

    public static void testCharacterCreation() throws IOException, URISyntaxException, NoSuchElementException {
        Path csvInputFile = Path.of(Objects.requireNonNull(Main.class.getResource("/characters.csv")).toURI());
        Path csvOutputFile = Path.of("updated_characters_1.csv");

        CsvReadWriteService csvReadWriteService = new CsvReadWriteService();
        ArrayList<Character> characters = csvReadWriteService.readCharacters(csvInputFile);

        CharactersCreateUpdateDeleteService charactersCreateUpdateDeleteService = new CharactersCreateUpdateDeleteService();

        Character newCharacter = new Character(
                "new name",
                "new status",
                "new species",
                "new type",
                "new gender",
                "new originName",
                "new locationName",
                "new created");

        charactersCreateUpdateDeleteService.addCharacter(characters, newCharacter);

        csvReadWriteService.writeCharacters(csvOutputFile, characters);

        System.out.println("List of characters with an added new character was written to " + csvOutputFile.toAbsolutePath());
    }

    public static void testCharacterUpdate() throws IOException, URISyntaxException, NoSuchElementException {
        Path csvInputFile = Path.of(Objects.requireNonNull(Main.class.getResource("/characters.csv")).toURI());
        Path csvOutputFile = Path.of("updated_characters_2.csv");

        CsvReadWriteService csvReadWriteService = new CsvReadWriteService();
        ArrayList<Character> characters = csvReadWriteService.readCharacters(csvInputFile);

        CharactersCreateUpdateDeleteService charactersCreateUpdateDeleteService = new CharactersCreateUpdateDeleteService();

        Character updatedCharacter = new Character(
                "updated name 1",
                "updated status 1",
                "updated species 1",
                "updated type 1",
                "updated gender 1",
                "updated originName 1",
                "updated locationName 1",
                "updated created 1");

        charactersCreateUpdateDeleteService.updateCharacter(characters, 10, updatedCharacter);

        charactersCreateUpdateDeleteService.updateCharacterName(characters, 15, "updated name 2");
        charactersCreateUpdateDeleteService.updateCharacterStatus(characters, 15, "updated status 2");
        charactersCreateUpdateDeleteService.updateCharacterSpecies(characters, 15, "updated species 2");
        charactersCreateUpdateDeleteService.updateCharacterType(characters, 15, "updated type 2");
        charactersCreateUpdateDeleteService.updateCharacterGender(characters, 15, "updated gender 2");
        charactersCreateUpdateDeleteService.updateCharacterOriginName(characters, 15, "updated originName 2");
        charactersCreateUpdateDeleteService.updateCharacterLocationName(characters, 15, "updated locationName 2");
        charactersCreateUpdateDeleteService.updateCharacterCreated(characters, 15, "updated created 2");

        csvReadWriteService.writeCharacters(csvOutputFile, characters);

        System.out.println("Updated characters with id 10 and id 15. List of characters with updated characters was written to " + csvOutputFile.toAbsolutePath());
    }

    public static void testCharacterDeletion() throws IOException, URISyntaxException, NoSuchElementException {
        Path csvInputFile = Path.of(Objects.requireNonNull(Main.class.getResource("/characters.csv")).toURI());
        Path csvOutputFile = Path.of("updated_characters_3.csv");

        CsvReadWriteService csvReadWriteService = new CsvReadWriteService();
        ArrayList<Character> characters = csvReadWriteService.readCharacters(csvInputFile);

        CharactersCreateUpdateDeleteService charactersCreateUpdateDeleteService = new CharactersCreateUpdateDeleteService();

        charactersCreateUpdateDeleteService.deleteCharacter(characters, 20);
        charactersCreateUpdateDeleteService.deleteCharacter(characters, 7);
        charactersCreateUpdateDeleteService.deleteCharacter(characters, 1);

        csvReadWriteService.writeCharacters(csvOutputFile, characters);

        System.out.println("Deleted characters with id 1, id 7 and id 20. List of characters with deleted characters was written to " + csvOutputFile.toAbsolutePath());
    }
}
