package com.matt1479.medicationorganizer.preferences;

import com.matt1479.medicationorganizer.security.AuthorizationService;
import com.matt1479.medicationorganizer.security.CurrentUser;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.matt1479.medicationorganizer.preferences.dto.PreferencesResponse;
import com.matt1479.medicationorganizer.users.User;
import com.matt1479.medicationorganizer.users.UserRepository;

@Service
public class PreferencesService {

    private final AuthorizationService authorizationService;
    private final CurrentUser currentUser;
    private final UserRepository userRepository;
    private final PreferencesRepository preferencesRepository;

    public PreferencesService(UserRepository userRepository, PreferencesRepository preferencesRepository,
            CurrentUser currentUser, AuthorizationService authorizationService) {
        this.userRepository = userRepository;
        this.preferencesRepository = preferencesRepository;
        this.currentUser = currentUser;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public PreferencesResponse createPreferences() {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found."));

        preferencesRepository.findByUserId(currentUser.getId())
                .ifPresent((p) -> {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Preferences already exist for this user.");
                });

        Preferences preferences = new Preferences(user);

        Preferences saved = preferencesRepository.save(preferences);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PreferencesResponse getPreferencesById(Long id) {
        authorizationService.requireAdmin();

        Preferences preferences = preferencesRepository.findById(id)
                .orElseThrow(this::notFound);

        return toResponse(preferences);
    }

    @Transactional(readOnly = true)
    public PreferencesResponse getOwnedPreferences() {
        Preferences preferences = findPreferences();

        return toResponse(preferences);
    }

    @Transactional(readOnly = true)
    public PreferencesResponse getPreferencesByIdAndUserId(Long id) {
        Preferences found = findAccessiblePreferencesById(id);
        return toResponse(found);
    }

    @Transactional(readOnly = true)
    public List<PreferencesResponse> getAllPreferences() {
        authorizationService.requireAdmin();

        List<Preferences> preferences = new ArrayList<>();

        preferencesRepository.findAll()
                .forEach((p) -> preferences.add(p));

        return toResponse(preferences);
    }

    @Transactional
    public void enableSimplifiedMode() {
        Preferences found = findPreferences();

        try {
            found.enableSimplifiedMode();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }

        preferencesRepository.save(found);
    }

    @Transactional
    public void disableSimplifiedMode() {
        Preferences found = findPreferences();

        try {
            found.disableSimplifiedMode();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }

        preferencesRepository.save(found);
    }

    @Transactional
    public void changeTextScale(int textScale) {
        Preferences found = findPreferences();

        try {
            found.setTextScale(textScale);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }

        preferencesRepository.save(found);
    }

    @Transactional
    public void enableHighContrast() {
        Preferences found = findPreferences();

        try {
            found.enableHighContrast();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }

        preferencesRepository.save(found);
    }

    @Transactional
    public void disableHighContrast() {
        Preferences found = findPreferences();

        try {
            found.disableHighContrast();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }

        preferencesRepository.save(found);
    }

    private PreferencesResponse toResponse(Preferences preferences) {
        return new PreferencesResponse(
                preferences.getId(),
                preferences.getUser().getId(),
                preferences.isSimplifiedMode(),
                preferences.getTextScale(),
                preferences.isHighContrast(),
                preferences.getUpdatedAt());
    }

    private List<PreferencesResponse> toResponse(List<Preferences> preferences) {
        return preferences
                .stream()
                .map((p) -> toResponse(p))
                .toList();
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Preferences not found.");
    }

    private Preferences findPreferences() {
        return preferencesRepository.findByUserId(currentUser.getId())
                .orElseThrow(this::notFound);
    }

    private Preferences findAccessiblePreferencesById(Long id) {
        if (authorizationService.isAdmin()) {
            return preferencesRepository.findById(id)
                .orElseThrow(this::notFound);
        }

        return preferencesRepository.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(this::notFound);
    }

}
