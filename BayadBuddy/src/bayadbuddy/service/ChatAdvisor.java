package bayadbuddy.service;

import java.util.List;

/** Abstraction so the rule-based bot can later be replaced by a real LLM API (TODO). */
public interface ChatAdvisor {
    String reply(String question);
    List<String> suggestions();
}
