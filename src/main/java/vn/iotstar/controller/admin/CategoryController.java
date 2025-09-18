package vn.iotstar.controller.admin;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import vn.iotstar.entity.CategoryEntity;
import vn.iotstar.model.CategoryModel;
import vn.iotstar.service.ICategoryService;

@Controller
@RequestMapping("admin/categories")
public class CategoryController {
    
    @Autowired
    ICategoryService categoryService;

    @GetMapping("add")
    public String add(ModelMap model) {
        CategoryModel catModel = new CategoryModel();
        catModel.setIsEdit(false);
        // chuyển dữ liệu từ model vào biến category để đưa lên view
        model.addAttribute("category", catModel);
        return "admin/categories/addOrEdit";
    }

    @PostMapping("saveOrUpdate")
    public ModelAndView saveOrUpdate(ModelMap model,  
        @Valid @ModelAttribute("category") CategoryModel cateModel, BindingResult result,
        RedirectAttributes redirectAttributes) {  // Thêm RedirectAttributes
        
        if(result.hasErrors()) {  
            return new ModelAndView("admin/categories/addOrEdit");  
        }  
        
        CategoryEntity entity = new CategoryEntity();  
        BeanUtils.copyProperties(cateModel, entity);  
        categoryService.save(entity);  
        
        String message = "";
        if(cateModel.getIsEdit() == true) {
            message = "Category is Edited!!!!!!!!";
        } else {
            message = "Category is saved!!!!!!!!";
        }
        
        // Sử dụng RedirectAttributes để truyền message qua redirect
        redirectAttributes.addFlashAttribute("message", message);
        
        return new ModelAndView("redirect:/admin/categories/searchpaginated?page=1&size=5");  
    }

    @GetMapping("")
    public String list(ModelMap model) {
        // gọi hàm findAll() trong service  
        List<CategoryEntity> list = categoryService.findAll();  
        // đưa dữ liệu list vào biến categories  
        model.addAttribute("categories", list);  
        return "admin/categories/list";  
    }  

    @GetMapping("edit/{id}")  
    public ModelAndView edit(ModelMap model, @PathVariable("id") Long id) {  
        Optional<CategoryEntity> opCategory = categoryService.findById(id);  
        CategoryModel cateModel = new CategoryModel();  
        
        // kiểm tra sự tồn tại của category  
        if(opCategory.isPresent()) {  
            CategoryEntity entity = opCategory.get();  
            // copy từ entity sang cateModel  
            BeanUtils.copyProperties(entity, cateModel);  
            cateModel.setIsEdit(true);  
            // gửi dữ liệu ra view  
            model.addAttribute("category", cateModel);  
            return new ModelAndView("admin/categories/addOrEdit", model);  
        }  
        
        model.addAttribute("message", "Category is not existed!!!!");  
        return new ModelAndView("forward:/admin/categories", model);  
    }  

    @GetMapping("delete/{id}")  
    public ModelAndView delete(ModelMap model, @PathVariable("id") Long id) {  
        categoryService.deleteById(id);  
        model.addAttribute("message", "Category is deleted!!!!");  
        return new ModelAndView("redirect:/admin/categories/searchpaginated?page=1&size=5", model);  
    }  

    @GetMapping("search")  
    public String search(ModelMap model, @RequestParam(name = "name", required = false) String name) {  
        List<CategoryEntity> list = null;  
        // tham số name không bắt buộc khi required=false  
        if(StringUtils.hasText(name)) {  
            list = categoryService.findByNameContaining(name);  
        } else {  
            list = categoryService.findAll();  
        }  
        model.addAttribute("categories", list);  
        return "admin/categories/search";  
    }  

    @GetMapping("searchpaginated")  
    public String searchPaginated(ModelMap model,
        @RequestParam(name = "name", required = false) String name,
        @RequestParam("page") Optional<Integer> page,
        @RequestParam("size") Optional<Integer> size) {
        
        int currentPage = page.orElse(1);
        int pageSize = size.orElse(5);
        
        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("name"));
        Page<CategoryEntity> resultPage = null;
        
        if(StringUtils.hasText(name)) { 
            resultPage = categoryService.findByNameContaining(name, pageable);
            model.addAttribute("name", name);
        } else { 
            resultPage = categoryService.findAll(pageable);
            model.addAttribute("name", ""); 
        }
        
        int totalPages = resultPage.getTotalPages();
        if(totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            
            if(totalPages > 5) {
                if(end == totalPages) start = end - 4;
                else if (start == 1) end = start + 4;
            }
            
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end)
                .boxed().collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        } 
        
        model.addAttribute("categoryPage", resultPage);
        return "admin/categories/searchpaginated";
    }
}