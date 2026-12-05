package com.mosioj.entrainements.service.admin;

import com.mosioj.entrainements.entities.SavedTraining;
import com.mosioj.entrainements.entities.Training;
import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.repositories.EntrainementRepository;
import com.mosioj.entrainements.repositories.SavedTrainingRepository;
import com.mosioj.entrainements.repositories.UserRepository;
import com.mosioj.entrainements.service.AbstractServiceTest;
import com.mosioj.entrainements.utils.TextUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import javax.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class AdminEntrainementServiceTest extends AbstractServiceTest<AdminEntrainementService> {

    public AdminEntrainementServiceTest() {
        super(new AdminEntrainementService());
    }

    @Test
    public void adminDeleteTrainings(@Mock HttpServletRequest request) throws Exception {
        Training training = new Training("mon entrainement créé", LocalDate.now());
        training.withSize(2000);
        EntrainementRepository.save(training);
        assertTrue(EntrainementRepository.getById(training.getId()).isPresent());
        assertTrue(EntrainementRepository.getAuditById(training.getId()).isEmpty());
        when(request.getInputStream()).thenReturn(stringParametersToIS("id=" + training.getId()));

        StringServiceResponse resp = doDelete(request);

        assertTrue(resp.isOK(), resp.toString());
        assertFalse(EntrainementRepository.getById(training.getId()).isPresent());
        assertFalse(EntrainementRepository.getAuditById(training.getId()).isEmpty());
    }

    @Test
    public void testDeleteWithSmiley(@Mock HttpServletRequest request) throws Exception {
        final String trainingText = "mon 👩‍🦰👱‍♀entrainement créé";
        Training training = new Training(trainingText, LocalDate.now());
        training.withSize(2000);
        training.setText(TextUtils.transformSmileyToCode(training.getText()));
        EntrainementRepository.save(training);

        training = EntrainementRepository.getById(training.getId()).orElseThrow(SQLException::new);
        assertEquals(trainingText, TextUtils.transformCodeToSmiley(training.getText()));
        when(request.getInputStream()).thenReturn(stringParametersToIS("id=" + training.getId()));

        StringServiceResponse resp = doDelete(request);

        assertTrue(resp.isOK(), resp.toString());
        assertFalse(EntrainementRepository.getById(training.getId()).isPresent());
    }

    @Test
    public void testDeleteIsRemovingTheAttachedSavedTraining(@Mock HttpServletRequest request) throws Exception {
        final User user = UserRepository.getUser(1).orElseThrow(SQLException::new);
        final String trainingText = "mon 👩‍🦰👱‍♀entrainement créé";
        Training training = new Training(trainingText, LocalDate.now());
        training.withSize(2000);
        training.setText(TextUtils.transformSmileyToCode(training.getText()));
        EntrainementRepository.save(training);
        SavedTrainingRepository.save(SavedTraining.of(user, training));

        training = EntrainementRepository.getById(training.getId()).orElseThrow(SQLException::new);
        assertEquals(trainingText, TextUtils.transformCodeToSmiley(training.getText()));
        assertTrue(SavedTrainingRepository.of(user, training).isPresent());
        when(request.getInputStream()).thenReturn(stringParametersToIS("id=" + training.getId()));

        StringServiceResponse resp = doDelete(request);

        assertTrue(resp.isOK(), resp.toString());
        assertFalse(EntrainementRepository.getById(training.getId()).isPresent());
        assertFalse(SavedTrainingRepository.of(user, training).isPresent());
    }
}