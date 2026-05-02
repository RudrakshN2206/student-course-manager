package com.assignment.studentcourse.controller;

import com.assignment.studentcourse.entity.Course;
import com.assignment.studentcourse.service.CourseService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/courses")
    public String listCourses(Model model) {
        model.addAttribute("courses", courseService.findAll());
        return "courses";
    }

    @GetMapping("/courses/new")
    public String showCreateForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("formTitle", "Add Course");
        return "course-form";
    }

    @PostMapping("/courses")
    public String createCourse(@Valid @ModelAttribute("course") Course course,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Add Course");
            return "course-form";
        }
        try {
            courseService.save(course);
            redirectAttributes.addFlashAttribute("successMessage", "Course saved successfully.");
            return "redirect:/courses";
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("code", "duplicate", "Course code must be unique.");
            model.addAttribute("formTitle", "Add Course");
            return "course-form";
        }
    }

    @GetMapping("/courses/edit/{id}")
    public String showUpdateForm(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.findById(id));
        model.addAttribute("formTitle", "Update Course");
        return "course-form";
    }

    @PostMapping("/courses/update/{id}")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("course") Course course,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            course.setId(id);
            model.addAttribute("formTitle", "Update Course");
            return "course-form";
        }
        try {
            course.setId(id);
            courseService.save(course);
            redirectAttributes.addFlashAttribute("successMessage", "Course updated successfully.");
            return "redirect:/courses";
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("code", "duplicate", "Course code must be unique.");
            model.addAttribute("formTitle", "Update Course");
            return "course-form";
        }
    }
}
