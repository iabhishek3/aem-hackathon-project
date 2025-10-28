(function() {
    'use strict';

    // Initialize carousel on page load
    document.addEventListener('DOMContentLoaded', function() {
        initializeCarousels();
    });

    function initializeCarousels() {
        const carousels = document.querySelectorAll('section.hero-section');

        carousels.forEach(function(carousel) {
            const slides = carousel.querySelectorAll('.hero-section__slide');
            const dots = carousel.querySelectorAll('.hero-section__dot');

            if (slides.length <= 1) {
                return; // No need for carousel if only one slide
            }

            let currentSlide = 0;
            let autoPlayInterval = null;
            const autoPlay = carousel.dataset.autoplay === 'true';
            const delay = parseInt(carousel.dataset.delay || 5) * 1000;

            // Function to show specific slide
            function showSlide(index) {
                // Hide all slides
                slides.forEach(function(slide) {
                    slide.classList.remove('active');
                });

                // Remove active class from all dots
                dots.forEach(function(dot) {
                    dot.classList.remove('active');
                });

                // Show current slide
                currentSlide = index;
                if (currentSlide >= slides.length) {
                    currentSlide = 0;
                }
                if (currentSlide < 0) {
                    currentSlide = slides.length - 1;
                }

                slides[currentSlide].classList.add('active');
                dots[currentSlide].classList.add('active');
            }

            // Function to go to next slide
            function nextSlide() {
                showSlide(currentSlide + 1);
            }

            // Add click handlers to dots
            dots.forEach(function(dot) {
                dot.addEventListener('click', function() {
                    const slideIndex = parseInt(this.dataset.slideIndex);
                    showSlide(slideIndex);

                    // Reset auto-play when user manually clicks
                    if (autoPlay) {
                        stopAutoPlay();
                        startAutoPlay();
                    }
                });
            });

            // Auto-play functionality
            function startAutoPlay() {
                if (autoPlay) {
                    autoPlayInterval = setInterval(nextSlide, delay);
                }
            }

            function stopAutoPlay() {
                if (autoPlayInterval) {
                    clearInterval(autoPlayInterval);
                    autoPlayInterval = null;
                }
            }

            // Pause on hover
            carousel.addEventListener('mouseenter', function() {
                if (autoPlay) {
                    stopAutoPlay();
                }
            });

            carousel.addEventListener('mouseleave', function() {
                if (autoPlay) {
                    startAutoPlay();
                }
            });

            // Keyboard navigation
            carousel.addEventListener('keydown', function(e) {
                if (e.key === 'ArrowLeft') {
                    showSlide(currentSlide - 1);
                    if (autoPlay) {
                        stopAutoPlay();
                        startAutoPlay();
                    }
                } else if (e.key === 'ArrowRight') {
                    showSlide(currentSlide + 1);
                    if (autoPlay) {
                        stopAutoPlay();
                        startAutoPlay();
                    }
                }
            });

            // Start auto-play if enabled
            startAutoPlay();
        });
    }

})();
