package com.hack.aem.poc.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class HeroSectionModel {

    @SlingObject
    private Resource resource;

    @ValueMapValue
    private String heading;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String heroImagePath;

    @ValueMapValue
    private String imageAlt;

    @ValueMapValue
    private String ctaText;

    @ValueMapValue
    private String ctaLink;

    @ValueMapValue
    private Boolean showArrow;

    @ValueMapValue
    private String backgroundColor;

    @ValueMapValue
    private String textColor;

    @ValueMapValue
    private String buttonColor;

    @ValueMapValue
    private String buttonTextColor;

    @ValueMapValue
    private Boolean autoPlay;

    @ValueMapValue
    private Integer autoPlayDelay;

    private List<HeroSlide> heroSlides;

    @PostConstruct
    protected void init() {
        // Set default values matching the design
        if (StringUtils.isEmpty(backgroundColor)) {
            backgroundColor = "#F5F0E8";
        }
        if (StringUtils.isEmpty(textColor)) {
            textColor = "#2D3748";
        }
        if (StringUtils.isEmpty(buttonColor)) {
            buttonColor = "#7BA7E9";
        }
        if (StringUtils.isEmpty(buttonTextColor)) {
            buttonTextColor = "#FFFFFF";
        }
        if (showArrow == null) {
            showArrow = true;
        }
        if (autoPlay == null) {
            autoPlay = true;
        }
        if (autoPlayDelay == null || autoPlayDelay < 2) {
            autoPlayDelay = 5;
        }

        // Process slides from multifield
        heroSlides = new ArrayList<>();
        Resource slidesResource = resource.getChild("slides");

        if (slidesResource != null) {
            // Sort children by name (item0, item1, item2, etc.) to maintain order
            List<Resource> slideResources = new ArrayList<>();
            slidesResource.getChildren().forEach(slideResources::add);

            // Sort by resource name to ensure correct order (item0, item1, item2...)
            slideResources.sort((r1, r2) -> {
                String name1 = r1.getName();
                String name2 = r2.getName();
                // Extract numeric part from "item0", "item1", etc.
                try {
                    int num1 = Integer.parseInt(name1.replaceAll("\\D+", ""));
                    int num2 = Integer.parseInt(name2.replaceAll("\\D+", ""));
                    return Integer.compare(num1, num2);
                } catch (NumberFormatException e) {
                    return name1.compareTo(name2);
                }
            });

            for (Resource slideResource : slideResources) {
                HeroSlide slide = new HeroSlide(slideResource);
                if (slide.isValid()) {
                    heroSlides.add(slide);
                }
            }
        }
    }

    public String getHeading() {
        return heading;
    }

    public String getDescription() {
        return description;
    }

    public String getHeroImagePath() {
        return heroImagePath;
    }

    public String getImageAlt() {
        return StringUtils.isNotEmpty(imageAlt) ? imageAlt : heading;
    }

    public String getCtaText() {
        return ctaText;
    }

    public String getCtaLink() {
        return ctaLink;
    }

    public Boolean getShowArrow() {
        return showArrow;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public String getTextColor() {
        return textColor;
    }

    public String getButtonColor() {
        return buttonColor;
    }

    public String getButtonTextColor() {
        return buttonTextColor;
    }

    public List<HeroSlide> getSlides() {
        return heroSlides;
    }

    public Boolean getAutoPlay() {
        return autoPlay;
    }

    public Integer getAutoPlayDelay() {
        return autoPlayDelay;
    }

    public boolean hasHeroImage() {
        return StringUtils.isNotEmpty(heroImagePath);
    }

    public boolean hasCTA() {
        return StringUtils.isNotEmpty(ctaText) && StringUtils.isNotEmpty(ctaLink);
    }

    public boolean hasSlides() {
        return heroSlides != null && !heroSlides.isEmpty();
    }

    public int getSlideCount() {
        if (hasSlides()) {
            return heroSlides.size();
        }
        // If no carousel slides but has default content, count as 1 slide
        return (StringUtils.isNotEmpty(heading)) ? 1 : 0;
    }

    // Inner class for slides
    public static class HeroSlide {
        private String slideHeading;
        private String slideDescription;
        private String slideImagePath;
        private String slideCtaText;
        private String slideCtaLink;

        public HeroSlide(Resource resource) {
            if (resource != null) {
                this.slideHeading = resource.getValueMap().get("slideHeading", String.class);
                this.slideDescription = resource.getValueMap().get("slideDescription", String.class);
                this.slideImagePath = resource.getValueMap().get("slideImagePath", String.class);
                this.slideCtaText = resource.getValueMap().get("slideCtaText", String.class);
                this.slideCtaLink = resource.getValueMap().get("slideCtaLink", String.class);
            }
        }

        public boolean isValid() {
            return StringUtils.isNotEmpty(slideHeading) || StringUtils.isNotEmpty(slideImagePath);
        }

        public String getSlideHeading() {
            return slideHeading;
        }

        public String getSlideDescription() {
            return slideDescription;
        }

        public String getSlideImagePath() {
            return slideImagePath;
        }

        public String getSlideCtaText() {
            return slideCtaText;
        }

        public String getSlideCtaLink() {
            return slideCtaLink;
        }

        public boolean hasSlideImage() {
            return StringUtils.isNotEmpty(slideImagePath);
        }

        public boolean hasSlideCTA() {
            return StringUtils.isNotEmpty(slideCtaText) && StringUtils.isNotEmpty(slideCtaLink);
        }
    }
}