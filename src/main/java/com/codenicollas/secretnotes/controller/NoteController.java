package com.codenicollas.secretnotes.controller;

import com.codenicollas.secretnotes.model.Note;
import com.codenicollas.secretnotes.service.NoteService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService service;

    @GetMapping
    public List<Note> list() {
        return service.getAllNotes();
    }

    @PostMapping
    public Note create(@RequestBody String content) {
        return service.createNote(content);
    }
}