package com.storecell_v02.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

	@GetMapping("/")
	public String showHomePage() {
		// Retorna o template Thymeleaf da tela inicial.
		return "index";
	}
}
