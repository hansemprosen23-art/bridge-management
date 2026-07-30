package com.codex.bridge.web;

import java.util.Map;
import javax.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute
    public void addCommonAttributes(Model model, HttpSession session) {
        Object currentUser = session.getAttribute("user");
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("readOnly", currentUser instanceof Map
            && "viewer".equals(((Map<?, ?>) currentUser).get("role")));
    }
}
