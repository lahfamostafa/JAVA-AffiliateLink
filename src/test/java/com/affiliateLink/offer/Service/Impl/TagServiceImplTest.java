package com.affiliateLink.offer.Service.Impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.affiliateLink.offer.Entity.Tag;
import com.affiliateLink.offer.Repository.TagRepository;

@ExtendWith(MockitoExtension.class)
class TagServiceImplTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagServiceImpl tagService;

    @Test
    void tagsDoiventEtreNormalisesEnMinusculesSansDoublonEtPartages() {
        // Given : le tag "cloud" existe déjà en base, "saas" n'existe pas encore
        Tag tagExistant = new Tag("cloud");
        tagExistant.setId(1L);

        when(tagRepository.findByName("cloud")).thenReturn(Optional.of(tagExistant));
        when(tagRepository.findByName("saas")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        // When : on passe des tags avec majuscules, espaces et doublon logique ("Cloud", " CLOUD ")
        Set<Tag> resultat = tagService.getOrCreateTags(Set.of("Cloud", " CLOUD ", "SaaS"));

        // Then : "cloud" est réutilisé sans création, et seul "saas" est créé en minuscules
        assertThat(resultat).extracting(Tag::getName).containsExactlyInAnyOrder("cloud", "saas");
        verify(tagRepository, times(1)).save(any(Tag.class));
    }
}
