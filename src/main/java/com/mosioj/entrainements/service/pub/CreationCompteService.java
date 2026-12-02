package com.mosioj.entrainements.service.pub;

import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.entities.UserRole;
import com.mosioj.entrainements.repositories.UserRepository;
import com.mosioj.entrainements.repositories.UserRoleRepository;
import com.mosioj.entrainements.service.AbstractService;
import com.mosioj.entrainements.service.response.ServiceResponse;
import com.mosioj.entrainements.utils.CaptchaHandler;
import com.mosioj.entrainements.utils.EmailSender;
import com.mosioj.entrainements.utils.UserUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/public/service/creation_compte")
public class CreationCompteService extends AbstractService {

    @Serial
    private static final long serialVersionUID = 2140508844182372665L;
    private static final Logger logger = LogManager.getLogger(CreationCompteService.class);
    private static final String HTTP_LOCALHOST_8080 = "http://localhost:8080";

    private List<String> checkParameters(String email, String pwd, String urlCalled, String captchaResponse) {
        List<String> errors = new ArrayList<>();
        EmailSender.checkEmailValidity(email, false, errors);

        if (pwd.length() < 8) {
            errors.add("Le mot de passe doit faire au moins 8 caractère. Un peu de sérieux tout de même !");
        }

        boolean captchaOk = urlCalled.startsWith(HTTP_LOCALHOST_8080) || CaptchaHandler.resolveIt(captchaResponse);
        if (!captchaOk) {
            errors.add("Une erreur est survenue lors de la validation du Captcha. Veuillez ré-essayer.");
        }

        return errors;
    }

    @Override
    protected void servicePost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email = request.getParameter("j_username").trim();
        String pwd = request.getParameter("j_password");
        String captchaResponse = request.getParameter("g_recaptcha_response");
        String urlCalled = request.getRequestURL().toString();

        logger.info("Demande de creation de compte pour {}", email);

        List<String> errors = checkParameters(email, pwd, urlCalled, captchaResponse);
        if (!errors.isEmpty()) {
            ServiceResponse.ko(errors, request).sentItAsJson(response);
            return;
        }

        String hashPwd = UserUtils.hashPwd(pwd);
        User user = new User(email, hashPwd);

        UserRepository.save(user);
        UserRoleRepository.save(UserRole.getStandardRoleFor(user));

        request.getSession().invalidate();

        String subject = "Nouvelle inscription - " + email;
        String message = "Une nouvelle personne vient de s'inscrire : " + email;
        UserRoleRepository.getUserRole(UserRole.ADMIN_ROLE)
                .forEach(u -> EmailSender.sendEmail(u.getEmail(), subject, message));

        ServiceResponse.ok(user, request).sentItAsJson(response);
    }
}