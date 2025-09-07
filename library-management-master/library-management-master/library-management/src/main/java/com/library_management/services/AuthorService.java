package com.library_management.services;

import com.library_management.dtos.AuthorDto;
import com.library_management.models.Author;
import com.library_management.repositories.AuthorRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthorService {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<AuthorDto> getAllAuthors() {
        return authorRepository.findAll().stream()
                .map(author -> modelMapper.map(author, AuthorDto.class))
                .collect(Collectors.toList());
    }

    public Optional<AuthorDto> getAuthorById(Long id) {
        return authorRepository.findById(id)
                .map(author -> modelMapper.map(author, AuthorDto.class));
    }

    public AuthorDto createAuthor(AuthorDto authorDto) {
        Author author = modelMapper.map(authorDto, Author.class);
        Author savedAuthor = authorRepository.save(author);
        return modelMapper.map(savedAuthor, AuthorDto.class);
    }

    public Optional<AuthorDto> updateAuthor(Long id, AuthorDto authorDto) {
        return authorRepository.findById(id)
                .map(existingAuthor -> {
                    existingAuthor.setFirstName(authorDto.getFirstName());
                    existingAuthor.setLastName(authorDto.getLastName());
                    existingAuthor.setBiography(authorDto.getBiography());
                    existingAuthor.setBirthDate(authorDto.getBirthDate());
                    Author savedAuthor = authorRepository.save(existingAuthor);
                    return modelMapper.map(savedAuthor, AuthorDto.class);
                });
    }

    public boolean deleteAuthor(Long id) {
        if (authorRepository.existsById(id)) {
            authorRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<AuthorDto> searchAuthorsByName(String firstName, String lastName) {
        List<Author> authors;
        if (firstName != null && lastName != null) {
            authors = authorRepository.findByFirstNameAndLastName(firstName, lastName)
                    .map(List::of)
                    .orElse(List.of());
        } else if (firstName != null) {
            authors = authorRepository.findByFirstNameContainingIgnoreCase(firstName);
        } else if (lastName != null) {
            authors = authorRepository.findByLastNameContainingIgnoreCase(lastName);
        } else {
            authors = authorRepository.findAll();
        }

        return authors.stream()
                .map(author -> modelMapper.map(author, AuthorDto.class))
                .collect(Collectors.toList());
    }

    public List<AuthorDto> getAuthorsByBookTitle(String title) {
        return authorRepository.findAuthorsByBookTitle(title).stream()
                .map(author -> modelMapper.map(author, AuthorDto.class))
                .collect(Collectors.toList());
    }
}
