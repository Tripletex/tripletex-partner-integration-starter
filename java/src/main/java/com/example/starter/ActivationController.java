package com.example.starter;

import com.example.starter.TokenStore.Connection;
import com.example.starter.TripletexClient.Company;
import com.example.starter.TripletexClient.ExchangeResult;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * A missing code or session, or a failed call to Tripletex, shows the customer templates/error.html.
 * Spring logs the error with the path, never the code or a token.
 */
@Controller
public class ActivationController {

    private static final String PENDING = "pendingConnection";

    private final TripletexClient tripletex;
    private final TokenStore tokenStore;

    public ActivationController(TripletexClient tripletex, TokenStore tokenStore) {
        this.tripletex = tripletex;
        this.tokenStore = tokenStore;
    }

    /**
     * Tripletex sends the customer here with a one-time code once they activate the integration.
     * The code is all the redirect carries: which company it is comes from exchanging it.
     */
    @GetMapping("/activate")
    public String activate(@RequestParam String code, HttpSession session) {
        session.setAttribute(PENDING, tripletex.exchangeCode(code));
        // A redirect also drops the used code from the address bar and the browser history.
        return "redirect:/confirm";
    }

    /**
     * The customer confirms the company before it is linked, so a forwarded activation link cannot connect
     * someone else's company. In your app, this is where you link the company to the signed-in user.
     */
    @GetMapping("/confirm")
    public String confirm(@SessionAttribute(PENDING) ExchangeResult exchange, Model model) {
        model.addAttribute("company", exchange.company());
        return "confirm";
    }

    @PostMapping("/confirm")
    public String connect(@SessionAttribute(PENDING) ExchangeResult exchange, HttpSession session, Model model) {
        session.removeAttribute(PENDING);
        Company company = exchange.company();
        String sessionToken = tripletex.createSessionToken(exchange.refreshToken());
        Company connectedCompany = tripletex.getCompany(sessionToken, company.id());
        tokenStore.save(new Connection(company.id(), company.name(), exchange.refreshToken()));
        model.addAttribute("company", connectedCompany);
        return "connected";
    }
}
