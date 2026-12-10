package com.qadam.controller;

import com.qadam.dto.CatalogDtos.CategoryDto;
import com.qadam.dto.CatalogDtos.PageDto;
import com.qadam.dto.CatalogDtos.ProfessionCard;
import com.qadam.dto.CatalogDtos.ProfessionDetail;
import com.qadam.dto.CatalogDtos.UniversityCard;
import com.qadam.dto.CatalogDtos.UniversityDetail;
import com.qadam.service.CatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Public catalog (no login needed): professions and universities. */
@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/professions")
    public PageDto<ProfessionCard> professions(@RequestParam(required = false) String q,
                                               @RequestParam(required = false) String category,
                                               @RequestParam(required = false) String demand,
                                               @RequestParam(required = false) Integer minSalary,
                                               @RequestParam(required = false) Integer educationRank,
                                               @RequestParam(required = false) String sort,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "12") int size,
                                               @RequestParam(defaultValue = "kk") String lang) {
        return catalog.listProfessions(q, category, demand, minSalary, educationRank, sort, page, size, lang);
    }

    @GetMapping("/professions/categories")
    public List<CategoryDto> categories(@RequestParam(defaultValue = "kk") String lang) {
        return catalog.categories(lang);
    }

    @GetMapping("/professions/{id}")
    public ProfessionDetail profession(@PathVariable Long id, @RequestParam(defaultValue = "kk") String lang) {
        return catalog.professionDetail(id, lang);
    }

    @GetMapping("/universities")
    public List<UniversityCard> universities(@RequestParam(required = false) String q,
                                             @RequestParam(required = false) String city,
                                             @RequestParam(required = false) String category,
                                             @RequestParam(required = false) String type,
                                             @RequestParam(defaultValue = "false") boolean dormitory,
                                             @RequestParam(defaultValue = "false") boolean military,
                                             @RequestParam(defaultValue = "kk") String lang) {
        return catalog.listUniversities(q, city, category, type, dormitory, military, lang);
    }

    @GetMapping("/universities/cities")
    public List<CategoryDto> cities(@RequestParam(defaultValue = "kk") String lang) {
        return catalog.universityCities(lang);
    }

    @GetMapping("/universities/{id}")
    public UniversityDetail university(@PathVariable Long id, @RequestParam(defaultValue = "kk") String lang) {
        return catalog.universityDetail(id, lang);
    }
}
