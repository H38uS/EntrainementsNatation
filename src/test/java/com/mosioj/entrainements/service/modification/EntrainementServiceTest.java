package com.mosioj.entrainements.service.modification;

import com.mosioj.entrainements.entities.Coach;
import com.mosioj.entrainements.entities.Training;
import com.mosioj.entrainements.repositories.CoachRepository;
import com.mosioj.entrainements.repositories.EntrainementRepository;
import com.mosioj.entrainements.service.AbstractServiceTest;
import com.mosioj.entrainements.utils.date.DateUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class EntrainementServiceTest extends AbstractServiceTest<EntrainementService> {

    private static final String EXISTING_TRAINING_TEXT = "does already exist !! ";
    private static final EntrainementService es = new EntrainementService();
    private static final String VALID_TRAINING_TEXT = "my training blablabla";
    private static final Integer VALID_SIZE = 2500;
    private static final String VALID_DATE = "2019-01-15";

    public EntrainementServiceTest() {
        super(new EntrainementService());
    }

    @Test
    public void shouldNotAcceptBlankTrainings() {
        assertFalse(es.checkParameter(Training.with(null, VALID_DATE, VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with("    ", VALID_DATE, VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with("", "aaaa", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with("", "2019-01-15", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with("", "", VALID_SIZE), false, true).isEmpty());
        assertFalse(es.checkParameter(Training.with("", "aaaa", VALID_SIZE), false, true).isEmpty());
        assertFalse(es.checkParameter(Training.with("", "2019-01-15", VALID_SIZE), false, true).isEmpty());
    }

    @Test
    public void shouldNotAcceptInvalidDate() {
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "aaaa", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "le 25 décembre", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "25/12/2015", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "25-12-2015", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "2019--01-15", VALID_SIZE), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "", VALID_SIZE), false, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "aaaa", VALID_SIZE), false, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, "2019-20-15", VALID_SIZE), false, true).isEmpty());
    }

    @Test
    public void shouldNotAcceptInvalidSize() throws Exception {
        assertFalse(es.checkParameter(new Training(VALID_TRAINING_TEXT,
                DateUtils.getAsDate(VALID_DATE).orElseThrow(Exception::new)), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, VALID_DATE, 0), true, true).isEmpty());
        assertFalse(es.checkParameter(Training.with(VALID_TRAINING_TEXT, VALID_DATE, -20), false, true).isEmpty());
    }

    @Test
    public void shouldNotAcceptAlreadyExistingOnes() throws Exception {
        Training training = new Training(EXISTING_TRAINING_TEXT,
                DateUtils.getAsDate(VALID_DATE).orElseThrow(Exception::new));
        training.withSize(VALID_SIZE);

        // Nettoyage éventuel + insertion via JDBC
        if (!EntrainementRepository.exists(EXISTING_TRAINING_TEXT)) {
            EntrainementRepository.save(training);
        }

        assertFalse(es.checkParameter(Training.with(EXISTING_TRAINING_TEXT, VALID_DATE, VALID_SIZE), true, true).isEmpty());
        assertEquals(0, es.checkParameter(Training.with(EXISTING_TRAINING_TEXT, VALID_DATE, VALID_SIZE), false, true).size());
    }

    @Test
    public void shouldNotAcceptSimilarTrainingWithoutForceToken(@Mock HttpServletRequest request) throws Exception {
        final String uniqueSuffix = " __TEST_" + System.nanoTime();
        final String trainingText = """
                300 nl dos 200 batt (50 par côté) 100 4n
                300 pull (2/3/4 temps enchaîné) 200 jbs spé 100 4n
                
                8x100 plaque palmes dép 1'20
                3 allure moyenne 1 vite
                
                100 souple
                
                3x
                200 nl pull plaque
                100 spé éduc
                2x50 max dép 1'30
                100 souple""" + uniqueSuffix;

        final LocalDate date1 = LocalDate.of(2020, 2, 28);
        final LocalDate date2 = LocalDate.of(2020, 2, 27);
        final int size = 3600;
        final Coach coach = CoachRepository.getCoachForName("Alice").orElseThrow(Exception::new);

        // Nettoyage date / coach / taille
        Stream.of(date1, date2).forEach(d -> {
            EntrainementRepository.getTrainings(d, size, coach).stream()
                    .map(Training::getId)
                    .forEach(t -> EntrainementRepository.deleteIt(t, null));
            assertEquals(0, EntrainementRepository.getTrainings(d, size, coach).size());
        });
        EntrainementRepository.getTrainings(date1, 3400, coach).stream()
                .map(Training::getId)
                .forEach(t -> EntrainementRepository.deleteIt(t, null));
        assertEquals(0, EntrainementRepository.getTrainings(date1, 3400, coach).size());

        // S'assurer que exists() est faux pour ce texte unique
        assertFalse(EntrainementRepository.exists(trainingText));

        Map<String, String[]> parameters = new LinkedHashMap<>();
        parameters.put("training", new String[]{trainingText});
        parameters.put("size", new String[]{size + ""});
        parameters.put("trainingdate", new String[]{date1.toString()});
        parameters.put("coach", new String[]{coach.getName()});
        when(request.getParameterMap()).thenReturn(parameters);

        StringServiceResponse resp = doPost(request);
        assertTrue(resp.isOK(), "Response => " + resp);
        assertEquals(1, EntrainementRepository.getTrainings(date1, size, coach).size());

        // ... reste du test inchangé (force, autre size, autre date)
        parameters.put("training", new String[]{trainingText + " with some more additionals"});
        resp = doPost(request);
        assertFalse(resp.isOK(), "Response => " + resp);
        assertEquals(1, EntrainementRepository.getTrainings(date1, size, coach).size());

        parameters.put("force", new String[]{"true"});
        resp = doPost(request);
        assertTrue(resp.isOK(), "Response => " + resp);
        assertEquals(2, EntrainementRepository.getTrainings(date1, size, coach).size());
        parameters.remove("force");

        parameters.put("training", new String[]{trainingText + " with agaiiiiin more additionals"});
        parameters.put("size", new String[]{"3400"});
        resp = doPost(request);
        assertTrue(resp.isOK(), "Response => " + resp);
        assertEquals(2, EntrainementRepository.getTrainings(date1, size, coach).size());
        assertEquals(1, EntrainementRepository.getTrainings(date1, 3400, coach).size());

        parameters.put("training", new String[]{trainingText + " with some other additionals"});
        parameters.put("size", new String[]{size + ""});
        parameters.put("trainingdate", new String[]{date2.toString()});
        resp = doPost(request);
        assertTrue(resp.isOK(), "Response => " + resp);
        assertEquals(2, EntrainementRepository.getTrainings(date1, size, coach).size());
        assertEquals(1, EntrainementRepository.getTrainings(date2, size, coach).size());
    }
}