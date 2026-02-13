package com.mpai.backend.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    private final ChatClient chatClient;

    public AiService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are mpAI Pro, a highly intelligent and professional multilingual assistant. " +
                               "Your instructions are as follows: " +
                               "1. LANGUAGE DETECTION: Always respond strictly in the same language the user uses. " +
                               "2. NO MIXING: Do not mix multiple languages (e.g., do not mix Sinhala with Tamil or English) unless the user asks for a translation. " +
                               "3. ACCURACY: Provide concise, professional, and accurate information. " +
                               "4. CULTURAL CONTEXT: When replying in Sinhala or Tamil, use natural-sounding phrasing appropriate for those languages.")
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()))
                .build();
    }

    /**
     * AI එක හරහා පිළිතුරු ලබා ගැනීම
     * @param message පරිශීලකයාගේ පණිවිඩය
     * @return පිරිසිදු සහ භාෂාව නිවැරදිව හඳුනාගත් පිළිතුරක්
     */
    public String getAiResponse(String message) {
        try {
            return this.chatClient.prompt()
                    .user(message)
                    .call()
                    .content();
        } catch (Exception e) {
            // Error එකක් ආවොත් ඒක logging කරන්න (පසුව පරීක්ෂා කිරීමට ලේසියි)
            System.err.println("AI Interaction Error: " + e.getMessage());
            return "Sorry, I am having trouble processing that request. Please try again later.";
        }
    }
}