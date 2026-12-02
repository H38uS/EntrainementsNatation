package com.mosioj.entrainements.service.pub;

import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.repositories.PasswordResetRequestRepository;
import com.mosioj.entrainements.repositories.UserRepository;
import com.mosioj.entrainements.service.AbstractService;
import com.mosioj.entrainements.service.response.ServiceResponse;
import com.mosioj.entrainements.utils.UserUtils;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serial;
import java.io.UnsupportedEncodingException;
import java.util.Optional;

@WebServlet("/public/service/new_mdp_from_reinit")
public class ModificationMdpService extends AbstractService {

    @Serial
    private static final long serialVersionUID = -3591869732984074965L;
    private static final Logger logger = LogManager.getLogger(ModificationMdpService.class);

    @Override
    protected void servicePost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setCharacterEncoding("UTF-8");
        } catch (UnsupportedEncodingException e1) {
            throw new IOException(e1.getMessage());
        }

        Optional<Long> userIdParam = getLongFromString(request.getParameter("user_id"));
        Optional<Long> tokenParam = getLongFromString(request.getParameter("token"));
        String pwd = request.getParameter("newpassword");
        String pwd2 = request.getParameter("newpassword2");

        if (userIdParam.isEmpty() || tokenParam.isEmpty()) {
            ServiceResponse.ko("Il manque des paramètres...", request).sentItAsJson(response);
            return;
        }
        if (StringUtils.isBlank(pwd) || StringUtils.isBlank(pwd2)) {
            ServiceResponse.ko("L'un des deux mots de passe est manquant...", request).sentItAsJson(response);
            return;
        }
        if (pwd.length() < 8) {
            ServiceResponse.ko("Le mot de passe doit faire au moins 8 caractères...", request).sentItAsJson(response);
            return;
        }
        if (!pwd.equals(pwd2)) {
            ServiceResponse.ko("Les deux mots de passe ne correspondent pas.", request).sentItAsJson(response);
            return;
        }

        long userId = userIdParam.get();
        long token = tokenParam.get();

        if (!PasswordResetRequestRepository.exists(userId, token)) {
            ServiceResponse.ko("Aucune demande trouvée en paramètre.", request).sentItAsJson(response);
            return;
        }

        Optional<User> pUser = UserRepository.getUser(userId);
        if (!pUser.isPresent()) {
            ServiceResponse.ko("L'utilisateur n'existe plus...", request).sentItAsJson(response);
            return;
        }

        User user = pUser.get();
        String hash = UserUtils.hashPwd(pwd);

        try {
            JdbcUtil.doInTransaction(() -> {
                user.setPassword(hash);
                UserRepository.update(user);
                PasswordResetRequestRepository.deleteForUser(userId);
            });
        } catch (RuntimeException e) {
            logger.error(e);
            ServiceResponse.ko("Une erreur est survenue. Veuillez essayer à nouveau.", request).sentItAsJson(response);
            return;
        }

        ServiceResponse.ok("Mot de passe modifié !", request).sentItAsJson(response);
    }
}