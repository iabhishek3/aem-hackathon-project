package com.hack.aem.poc.core.models;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sling Model for Four Card Feature Section Component
 * 
 * This model represents a content section with a header (heading + description)
 * and a grid of 4 feature cards. Each card contains an image, title, and description.
 * All content is author-configurable through the AEM dialog.
 * 
 * @author AEM Component Engineer
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class},
       adapters = FourCardFeatureSectionModel.class,
       resourceType = "hackaempoc/components/four_card_feature_section",
       defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class FourCardFeatureSectionModel {

    // ==================== Section-Level Properties ====================

    /**
     * Background color for the entire section
     */
    @ValueMapValue
    @Default(values = "#FFFFFF")
    private String backgroundColor;

    /**
     * Primary heading text with optional HTML for styled spans
     * Example: "Life Beyond <span style='color:#4A9EE5'>Work</span>"
     */
    @ValueMapValue
    private String heading;

    /**
     * Descriptive paragraph text displayed below the heading
     */
    @ValueMapValue
    private String description;

    // ==================== Color Properties ====================

    /**
     * Primary color for heading text
     */
    @ValueMapValue
    @Default(values = "#2D3748")
    private String headingPrimaryColor;

    /**
     * Accent color for styled heading text (e.g., highlighted words)
     */
    @ValueMapValue
    @Default(values = "#4A9EE5")
    private String headingAccentColor;

    /**
     * Primary text color for description
     */
    @ValueMapValue
    @Default(values = "#4A5568")
    private String textPrimaryColor;

    /**
     * Secondary text color for card descriptions
     */
    @ValueMapValue
    @Default(values = "#718096")
    private String textSecondaryColor;

    /**
     * Color for card titles
     */
    @ValueMapValue
    @Default(values = "#2D3748")
    private String cardTitleColor;

    // ==================== Repeating Cards ====================

    /**
     * Child resource containing the list of feature cards
     */
    @ChildResource
    private List<Resource> cards;

    @ChildResource(name = "cards")
    private Resource cardsParent;

    /**
     * Validated list of card items
     */
    private List<Card> validatedCards;

    // ==================== Initialization ====================

    /**
     * Post-construct initialization to validate and process cards
     */
    @PostConstruct
    protected void init() {
        validatedCards = new ArrayList<>();

        // Collect from list injection (children under 'cards')
        if (cards != null && !cards.isEmpty()) {
            for (Resource cardResource : cards) {
                Card card = new Card(cardResource);
                if (card.isValid()) {
                    validatedCards.add(card);
                }
            }
        }

        // Fallback: iterate direct children of 'cards' parent if list injection didn't populate
        if ((validatedCards == null || validatedCards.isEmpty()) && cardsParent != null) {
            for (Resource child : cardsParent.getChildren()) {
                Card card = new Card(child);
                if (card.isValid()) {
                    validatedCards.add(card);
                }
            }
        }
    }

    // ==================== Public Getters ====================

    /**
     * Gets the background color for the section
     * 
     * @return the background color hex code (default: #FFFFFF)
     */
    public String getBackgroundColor() {
        return backgroundColor;
    }

    /**
     * Gets the section heading text (may contain HTML)
     * 
     * @return the heading text
     */
    public String getHeading() {
        return heading;
    }

    /**
     * Gets the section description text
     * 
     * @return the description text
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the primary heading color
     * 
     * @return the heading primary color hex code
     */
    public String getHeadingPrimaryColor() {
        return headingPrimaryColor;
    }

    /**
     * Gets the accent color for highlighted heading text
     * 
     * @return the heading accent color hex code
     */
    public String getHeadingAccentColor() {
        return headingAccentColor;
    }

    /**
     * Gets the primary text color for description
     * 
     * @return the text primary color hex code
     */
    public String getTextPrimaryColor() {
        return textPrimaryColor;
    }

    /**
     * Gets the secondary text color for card descriptions
     * 
     * @return the text secondary color hex code
     */
    public String getTextSecondaryColor() {
        return textSecondaryColor;
    }

    /**
     * Gets the color for card titles
     * 
     * @return the card title color hex code
     */
    public String getCardTitleColor() {
        return cardTitleColor;
    }

    /**
     * Gets the list of validated feature cards
     * 
     * @return immutable list of Card objects
     */
    public List<Card> getCards() {
        return validatedCards != null ? Collections.unmodifiableList(validatedCards) : Collections.emptyList();
    }

    /**
     * Gets the count of valid cards
     * 
     * @return the number of cards
     */
    public int getCardsCount() {
        return validatedCards != null ? validatedCards.size() : 0;
    }

    /**
     * Checks if the component has valid content to display
     * 
     * @return true if heading or description exists, or if cards are present
     */
    public boolean isValid() {
        return (heading != null && !heading.isEmpty()) || 
               (description != null && !description.isEmpty()) || 
               getCardsCount() > 0;
    }

    /**
     * Builds inline CSS custom properties string for safe style binding
     * in HTL using context='styleString'.
     */
    public String getInlineStyle() {
        StringBuilder sb = new StringBuilder();
        if (backgroundColor != null && !backgroundColor.isEmpty()) {
            sb.append("--four-card-bg:").append(backgroundColor).append(';');
        }
        if (headingPrimaryColor != null && !headingPrimaryColor.isEmpty()) {
            sb.append("--four-card-heading-primary:").append(headingPrimaryColor).append(';');
        }
        if (headingAccentColor != null && !headingAccentColor.isEmpty()) {
            sb.append("--four-card-heading-accent:").append(headingAccentColor).append(';');
        }
        if (textPrimaryColor != null && !textPrimaryColor.isEmpty()) {
            sb.append("--four-card-text-primary:").append(textPrimaryColor).append(';');
        }
        if (textSecondaryColor != null && !textSecondaryColor.isEmpty()) {
            sb.append("--four-card-text-secondary:").append(textSecondaryColor).append(';');
        }
        if (cardTitleColor != null && !cardTitleColor.isEmpty()) {
            sb.append("--four-card-card-title:").append(cardTitleColor).append(';');
        }
        return sb.toString();
    }

    // ==================== Inner Card Class ====================

    /**
     * Inner class representing a single feature card
     */
    public class Card {
        private final Resource resource;
        private String imagePath;
        private String imageAlt;
        private String title;
        private String description;

        /**
         * Constructor that initializes card from a resource
         * 
         * @param resource the card resource
         */
        public Card(Resource resource) {
            this.resource = resource;
            if (resource != null) {
                this.imagePath = resource.getValueMap().get("imagePath", String.class);
                this.imageAlt = resource.getValueMap().get("imageAlt", String.class);
                this.title = resource.getValueMap().get("title", String.class);
                this.description = resource.getValueMap().get("description", String.class);
            }
        }

        /**
         * Gets the image path for the card
         * 
         * @return the image path
         */
        public String getImagePath() {
            return imagePath;
        }

        /**
         * Gets the image alt text
         * 
         * @return the image alt text
         */
        public String getImageAlt() {
            return imageAlt;
        }

        /**
         * Gets the card title
         * 
         * @return the card title
         */
        public String getTitle() {
            return title;
        }

        /**
         * Gets the card description
         * 
         * @return the card description
         */
        public String getDescription() {
            return description;
        }

        /**
         * Validates if the card has minimum required content
         * A card is valid if it has at least a title
         * 
         * @return true if the card has a title
         */
        public boolean isValid() {
            return title != null && !title.trim().isEmpty();
        }
    }
}
