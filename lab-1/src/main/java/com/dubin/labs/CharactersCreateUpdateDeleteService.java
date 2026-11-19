package com.dubin.labs;

import java.util.ArrayList;
import java.util.NoSuchElementException;

public class CharactersCreateUpdateDeleteService {

    public Character getCharacterById(ArrayList<Character> characters, int id) throws NoSuchElementException {
        for (Character character : characters) {
            if (character.getId() == id) return character;
        }
        throw new NoSuchElementException("Error: no characters with given id.");
    }

    public void addCharacter(ArrayList<Character> characters, Character character) {
        int newId = characters.size() + 1;
        if (character.getId() != newId) {
            character.setId(newId);
        }
        characters.add(character);
    }

    public void updateCharacter(ArrayList<Character> characters, int id, Character character) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setName(character.getName());
        c.setStatus(character.getStatus());
        c.setSpecies(character.getSpecies());
        c.setType(character.getType());
        c.setGender(character.getGender());
        c.setOriginName(character.getOriginName());
        c.setLocationName(character.getLocationName());
        c.setCreated(character.getCreated());
    }

    public void updateCharacterName(ArrayList<Character> characters, int id, String name) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setName(name);
    }

    public void updateCharacterStatus(ArrayList<Character> characters, int id, String status) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setStatus(status);
    }

    public void updateCharacterSpecies(ArrayList<Character> characters, int id, String species) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setSpecies(species);
    }

    public void updateCharacterType(ArrayList<Character> characters, int id, String type) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setType(type);
    }

    public void updateCharacterGender(ArrayList<Character> characters, int id, String gender) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setGender(gender);
    }

    public void updateCharacterOriginName(ArrayList<Character> characters, int id, String originName) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setOriginName(originName);
    }

    public void updateCharacterLocationName(ArrayList<Character> characters, int id, String locationName) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setLocationName(locationName);
    }

    public void updateCharacterCreated(ArrayList<Character> characters, int id, String created) throws NoSuchElementException {
        Character c = getCharacterById(characters, id);
        c.setCreated(created);
    }

    public void deleteCharacter(ArrayList<Character> characters, int id) throws NoSuchElementException {
        Character character = getCharacterById(characters, id);
        characters.remove(character);
        for (int i = id - 1; i < characters.size(); ++i) {
            characters.get(i).setId(i + 1);
        }
    }
}
