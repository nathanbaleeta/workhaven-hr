package com.workhavenhr.coreservice.service;

import com.workhavenhr.coreservice.model.entity.Contractor;
import com.workhavenhr.coreservice.repository.ContractorRepository;
import com.workhavenhr.coreservice.service.impl.ContractorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContractorServiceImplTest {

    @Mock
    private ContractorRepository contractorRepository;

    @InjectMocks
    private ContractorServiceImpl contractorServiceImpl;

    private Contractor contractor;

    @BeforeEach
    void setUp() {
        contractor = new Contractor();
        contractor.setId(1L);

        // User-generic fields
        contractor.setFirstName("Jane");
        contractor.setLastName("Smith");
        contractor.setEmail("jane.smith@example.com");
        contractor.setDob(LocalDate.of(1990, 5, 15));
        contractor.setPhoneNumber("+256700000000");
        contractor.setNin("CM90001234ABCD");
        contractor.setPassword("securePassword123");

        // Contractor-specific fields
        contractor.setDailyRate(100.0);
        contractor.setContractDurationDays(60);

    }

    // ---------------------------------------- Test 1 -----------------------------------------------------

    @Test
    void createContractor_Success() {
        // Arrange
        when(contractorRepository.save(contractor)).thenReturn(contractor);

        // Act
        Contractor savedContractor = contractorServiceImpl.createContractor(contractor);

        // Assert
        assertNotNull(savedContractor);
        assertEquals("Jane", savedContractor.getFirstName());
        assertEquals("jane.smith@example.com", savedContractor.getEmail());
        assertEquals(100.0, savedContractor.getDailyRate());
        assertEquals(60, savedContractor.getContractDurationDays());

        // Verify interactions
        verify(contractorRepository, times(1)).save(contractor); // Optional but recommended
    }

    // ---------------------------------------- Test 2 -----------------------------------------------------
    @Test
    @DisplayName("Should successfully return single contractor record when contractor exists")
    void getContractorById_Success() {
        // Arrange
        when(contractorRepository.findById(1L)).thenReturn(Optional.of(contractor));

        // Act
        Optional<Contractor> foundContractor = contractorServiceImpl.getContractorById(1L);

        // Assert
        assertNotNull(foundContractor);
        assertEquals(1L, foundContractor.get().getId());

        // Verify interactions
        verify(contractorRepository, times(1)).findById(1L);
    }

    // ---------------------------------------- Test 3 -----------------------------------------------------
    @Test
    void getAllContractors_Success() {
        Contractor contractor1 = new Contractor();
        contractor1.setId(1L);

        // User-generic fields
        contractor1.setFirstName("Tom");
        contractor1.setLastName("Justin");
        contractor1.setEmail("tom.justin@example.com");
        contractor1.setDob(LocalDate.of(1990, 5, 15));
        contractor1.setPhoneNumber("+256712345678");
        contractor1.setNin("CM90001234ABCF");
        contractor1.setPassword("securePassword123");

        // Contractor-specific fields
        contractor1.setDailyRate(100.0);
        contractor1.setContractDurationDays(30);

        // Arrange
        when(contractorRepository.findAll()).thenReturn(List.of(contractor, contractor1));

        // Act
        List<Contractor> contractors = contractorServiceImpl.getAllContractors();

        // Assert
        assertEquals(2, contractors.size());

        // Verify interactions
        verify(contractorRepository, times(1)).findAll();
    }

    // ---------------------------------------- Test 4 -----------------------------------------------------
    @Test
    void updateContractor_Success() {

        // Set up
        Long id = 1L;
        Contractor existing = new Contractor();
        Contractor details = new Contractor();
        details.setFirstName("Tom");
        details.setLastName("Justin David");
        details.setEmail("tom.justin@example.com");
        details.setDob(LocalDate.of(1990, 5, 15));
        details.setPhoneNumber("+256712345678");
        details.setNin("CM90001234ABCF");
        details.setDailyRate(150.0);
        details.setContractDurationDays(90);

        // Arrange
        when(contractorRepository.findById(id)).thenReturn(Optional.of(existing));
        when(contractorRepository.save(existing)).thenReturn(existing);

        // Act
        Optional<Contractor> result =
                contractorServiceImpl.updateContractor(id, details);

        // Assert
        assertTrue(result.isPresent());
        assertSame(existing, result.get());
        assertAll(
                () -> assertEquals("Tom", existing.getFirstName()),
                () -> assertEquals("Justin David", existing.getLastName()),
                () -> assertEquals("tom.justin@example.com", existing.getEmail()),
                () -> assertEquals(LocalDate.of(1990, 5, 15), existing.getDob()),
                () -> assertEquals("+256712345678", existing.getPhoneNumber()),
                () -> assertEquals("CM90001234ABCF", existing.getNin()),
                () -> assertEquals(150.0, existing.getDailyRate()),
                () -> assertEquals(90, existing.getContractDurationDays())
        );

        // Verify
        verify(contractorRepository).save(existing);
    }

    // ---------------------------------------- Test 5 -----------------------------------------------------
    @Test
    void updateContractor_whenDoesNotExist_NotSuccessful() {
        // Set up
        Long id = 1L;
        Contractor details = new Contractor();

        // Arrange
        when(contractorRepository.findById(id)).thenReturn(Optional.empty());

        // Act
        Optional<Contractor> result =
                contractorServiceImpl.updateContractor(id, details);

        // Assert
        assertTrue(result.isEmpty());

        // Verify
        verify(contractorRepository, never()).save(any(Contractor.class));
    }








}
