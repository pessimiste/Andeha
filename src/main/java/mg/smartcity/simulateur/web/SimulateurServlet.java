package mg.smartcity.simulateur.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Serves the initial model viewer; no simulation or persistence yet. */
@WebServlet(urlPatterns = {"/simulateur", "/simulateur/"})
public final class SimulateurServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/simulateur/index.jsp").forward(request, response);
    }
}
