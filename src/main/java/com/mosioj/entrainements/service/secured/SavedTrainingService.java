package com.mosioj.entrainements.service.secured;

import com.mosioj.entrainements.entities.SavedTraining;
import com.mosioj.entrainements.entities.Training;
import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.repositories.EntrainementRepository;
import com.mosioj.entrainements.repositories.SavedTrainingRepository;
import com.mosioj.entrainements.service.AbstractService;
import com.mosioj.entrainements.service.response.ServiceResponse;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/protected/service/saved_training")
public class SavedTrainingService extends AbstractService {

    @Override
    protected void serviceGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        final List<Training> trainings = SavedTrainingRepository.getSavedTrainingsOf(getConnectedUser(request));
        trainings.forEach(Training::setSavedByCurrentUser);
        ServiceResponse.ok(trainings, request).sentItAsJson(response);
    }

    @Override
    protected void servicePost(HttpServletRequest request, HttpServletResponse response) throws Exception {
        final String trainingParamValue = request.getParameter("trainingId");
        try {
            getIntegerFromString(trainingParamValue)
                    .map(Integer::longValue)
                    .flatMap(EntrainementRepository::getById)
                    .map(t -> SavedTraining.of(getConnectedUser(request), t))
                    .ifPresent(SavedTrainingRepository::save);

            ServiceResponse.ok("OK", request).sentItAsJson(response);
        } catch (Exception e) {
            // Contrainte unique violée
            throw new Exception("Cet entrainement fait déjà parti de vos favoris.");
        }
    }

    @Override
    protected void serviceDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        final String trainingParamValue = getParameterMapForPutAndDelete(request).get("trainingId");
        final User connectedUser = getConnectedUser(request);

        getIntegerFromString(trainingParamValue)
                .map(Integer::longValue)
                .flatMap(EntrainementRepository::getById)
                .ifPresent(t -> SavedTrainingRepository.delete(connectedUser, t));

        ServiceResponse.ok("OK", request).sentItAsJson(response);
    }
}