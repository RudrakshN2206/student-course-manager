package com.assignment.studentcourse.controller;

import com.assignment.studentcourse.entity.Student;
import com.assignment.studentcourse.service.CourseService;
import com.assignment.studentcourse.service.StudentService;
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
public class StudentController {

    private final StudentService studentService;
    private final CourseService courseService;

    public StudentController(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping("/students")
    public String listStudents(Model model) {
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("studentCourseDetails", studentService.findStudentCourseDetails());
        return "students";
    }

    @GetMapping("/students/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("formTitle", "Add Student");
        return "student-form";
    }

    @PostMapping("/students")
    public String createStudent(@Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("courses", courseService.findAll());
            model.addAttribute("formTitle", "Add Student");
            return "student-form";
        }
        try {
            studentService.save(student);
            redirectAttributes.addFlashAttribute("successMessage", "Student saved successfully.");
            return "redirect:/students";
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("email", "duplicate", "Email must be unique.");
            model.addAttribute("courses", courseService.findAll());
            model.addAttribute("formTitle", "Add Student");
            return "student-form";
        }
    }

    @GetMapping("/students/edit/{id}")
    public String showUpdateForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("formTitle", "Update Student");
        return "student-form";
    }

    @PostMapping("/students/update/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (bindingResult.hasErrors()) {
            student.setId(id);
            model.addAttribute("courses", courseService.findAll());
            model.addAttribute("formTitle", "Update Student");
            return "student-form";
        }
        try {
            student.setId(id);
            studentService.save(student);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully.");
            return "redirect:/students";
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("email", "duplicate", "Email must be unique.");
            model.addAttribute("courses", courseService.findAll());
            model.addAttribute("formTitle", "Update Student");
            return "student-form";
        }
    }
}
