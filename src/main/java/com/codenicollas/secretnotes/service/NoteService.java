package com.codenicollas.secretnotes.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.codenicollas.secretnotes.model.Note;
import com.codenicollas.secretnotes.repository.NoteRepository;
import com.codenicollas.secretnotes.utils.CryptoUtils;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class NoteService {

    private final CryptoUtils cryptoUtils;
    private final NoteRepository repository;

    public Note createNote(String rawText) {
        String encryptedText = cryptoUtils.encrypt(rawText);

        Note note = new Note(encryptedText);
        return repository.save(note);
    }

    public List<Note> getAllNotes() {
        List<Note> notes = repository.findAll();

        notes.forEach(note -> {
            String decryptedText = cryptoUtils.decrypt(note.getText());
            note.setText(decryptedText);
        });

        return notes;
    }
}