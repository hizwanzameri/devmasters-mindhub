package com.example.mindhub.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

import com.example.mindhub.model.LearningModule;

// Keeps the modules in memory. Replace the list with a DAO when the database is added.
@Component
public class ModuleService {
    public record Reflection(String question, String answer) {
    }

    private static final List<Reflection> REFLECTIONS = List.of(
            new Reflection("What are the key signs of mental health issues?",
                    "Lasting changes in mood, sleep, appetite, concentration or interest in daily activities."),
            new Reflection("How does mental health impact overall well-being?",
                    "It affects how we think, study, handle stress, look after our body and relate to others."),
            new Reflection("What are the advantages of seeking therapy for mental health?",
                    "Therapy gives a safe space to talk, understand your feelings and learn ways to cope."),
            new Reflection("Why is supporting mental health initiatives crucial for communities?",
                    "It reduces stigma and helps people to get support earlier."),
            new Reflection("What obstacles do individuals face when accessing mental health care?",
                    "Common obstacles are stigma, cost, long waiting times and not knowing where to get help."));

    private final List<LearningModule> modules = new CopyOnWriteArrayList<>();
    private int nextId = 1;

    public ModuleService() {
        // Placeholder clip until the real video is uploaded
        LearningModule first = new LearningModule("Understanding Mental Health",
                "Explore essential mental health concepts tailored for university students.", "Video",
                "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4", "Active");
        first.setViews(1000);
        first.setLikes(100);
        first.setDislikes(2);
        add(first);

        add(new LearningModule("Stress Management Techniques",
                "Learn effective strategies to manage stress and improve your well-being.", "Article",
                "Break large tasks into small steps, take short breaks, stay active and talk to someone you trust.",
                "Active"));
        add(new LearningModule("Mindfulness and Meditation",
                "Discover mindfulness practices to enhance focus and reduce anxiety.", "Article",
                "Sit comfortably, breathe slowly and notice each breath. When your mind wanders, gently return to it.",
                "Active"));
        add(new LearningModule("Counseling Services",
                "Find professional counseling services available on campus.", "Article",
                "Counselors offer private sessions to help you talk through personal and study problems.", "Active"));
        add(new LearningModule("The Science of Sleep",
                "Find out how sleep supports your mood and memory.", "Quiz",
                "How many hours did you sleep last night? Think about how it affected your day.", "Active"));
        add(new LearningModule("Exploring Emotional Intelligence",
                "Learn to recognise and manage your emotions.", "Article",
                "Name what you feel, ask what caused it, then choose how you want to respond.", "Active"));
        add(new LearningModule("Building Resilience in Youth",
                "Follow a short story about recovering from setbacks.", "Comic",
                "A student fails a test, asks for help and tries again.", "Hidden"));
    }

    public List<LearningModule> getActiveModules() {
        return modules.stream().filter(LearningModule::isActive).toList();
    }

    // An empty category or status means no filter
    public List<LearningModule> getModules(String category, String status) {
        return modules.stream()
                .filter(module -> category.isEmpty() || category.equals(module.getCategory()))
                .filter(module -> status.isEmpty() || status.equals(module.getStatus()))
                .toList();
    }

    public LearningModule getModule(int id) {
        return modules.stream()
                .filter(module -> module.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public synchronized void add(LearningModule module) {
        module.setId(nextId++);
        modules.add(module);
    }

    public void update(LearningModule existing, LearningModule changes) {
        existing.setTitle(changes.getTitle());
        existing.setDescription(changes.getDescription());
        existing.setCategory(changes.getCategory());
        existing.setContent(changes.getContent());
        existing.setStatus(changes.getStatus());

        if (changes.isImageUploaded()) {
            existing.setImage(changes.getImage());
            existing.setImageType(changes.getImageType());
        }
    }

    public boolean delete(int id) {
        return modules.removeIf(module -> module.getId() == id);
    }

    public List<Reflection> getReflections() {
        return REFLECTIONS;
    }
}
