package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private CategoryServiceImpl categoryService;

    /*
    커스텀 예외 및 메세지 확인
     */
    @Test
    void getAllCategoriesThrowsAPIExceptionWhenPageIsEmpty() {
        when(categoryRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        assertThatThrownBy(() ->
                categoryService.getAllCategories(0, 10, "categoryName", "asc"))
                .isInstanceOf(APIException.class)
                .hasMessage("No Category Created till now.");
    }


    @Test
    void deleteCategoryThrowsResourceNotFoundExceptionWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.deleteCategory(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Category not found with categoryId: 99");
    }

    @Test
        void getAllCategoriesReturnsPageContentAndMetadata() {
        Pageable pageable = Pageable.ofSize(2).withPage(1);
        List<Category> categories = List.of(
                new Category(3L, "Books", List.of()),
                new Category(4L, "Games", List.of())
        );
        Page<Category> page = new PageImpl<>(categories, pageable, 5);
        when(categoryRepository.findAll(any(Pageable.class))).thenReturn(page);

        CategoryResponse response =
                categoryService.getAllCategories(1, 2, "categoryName", "asc");

        assertThat(response.getContent())
                .extracting("categoryName")
                .containsExactly("Books", "Games");
        assertThat(response.getPageNumber()).isEqualTo(1);
        assertThat(response.getPageSize()).isEqualTo(2);
        assertThat(response.getTotalElements()).isEqualTo(5);
        assertThat(response.getTotalPages()).isEqualTo(3);
        assertThat(response.isLastPage()).isFalse();
    }

    @Test
    void getAllCategoriesPassesRequestedPageAndDescendingSortToRepository() {
        Category category = new Category(1L, "Books", List.of());
        when(categoryRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(category)));

        categoryService.getAllCategories(2, 5, "categoryName", "desc");

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(categoryRepository).findAll(pageableCaptor.capture());

        Pageable captured = pageableCaptor.getValue();
        assertThat(captured.getPageNumber()).isEqualTo(2);
        assertThat(captured.getPageSize()).isEqualTo(5);
        assertThat(captured.getSort().getOrderFor("categoryName")).isNotNull();
        assertThat(captured.getSort().getOrderFor("categoryName").isDescending()).isTrue();
    }
}
