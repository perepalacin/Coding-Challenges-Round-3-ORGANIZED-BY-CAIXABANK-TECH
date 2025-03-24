package com.round3.realestate.service;

import com.round3.realestate.entity.PropertyDao;
import com.round3.realestate.exception.ScrapeException;
import com.round3.realestate.payload.requests.ScrapeRequest;
import com.round3.realestate.payload.responses.ScrapeResponse;
import com.round3.realestate.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;

    public PropertyDao getById(long propertyId) {
        return propertyRepository.findById(propertyId).orElse(null);
    }

    public ScrapeResponse scrapeUrl (ScrapeRequest scrapeRequest) {
        try {
            Connection connection = Jsoup
                    .connect(scrapeRequest.getUrl()).timeout(5000)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/89.0.4389.82 Safari/537.36")
                    .header("accept-encoding", "gzip, deflate, br")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7")
                    .header("Accept-Language", "es-ES,es;q=0.9")
                    .referrer("http://www.google.com");

            Document doc = connection.get();

            Elements propertyTitle = doc.select(".main-info__title-main");
            String fullTitle = propertyTitle.isEmpty() ? "" : Objects.requireNonNull(propertyTitle.first()).text();
            String firstWord =  fullTitle.contains(" ") ? fullTitle.split(" ")[0] : fullTitle;

            Elements propertyFeatures = doc.select(".info-features span");
            String size = !propertyFeatures.isEmpty() ? propertyFeatures.get(0).text() : "Not found";
            String rooms = propertyFeatures.size() > 1 ? propertyFeatures.get(1).text() : "Not found";

            Elements propertyPrice = doc.select(".info-data-price .txt-bold");
            String priceText = propertyPrice.text().replace(".", "").replace(",", ".");
            BigDecimal price = BigDecimal.valueOf(Long.parseLong(priceText));

            Elements propertyLocation = doc.select(".main-info__title-minor");
            String location = propertyLocation.isEmpty() ? "Location not found" : Objects.requireNonNull(propertyLocation.first()).text();

            ScrapeResponse response = new ScrapeResponse(
                    new ScrapeResponse.PropertyData(
                    fullTitle,
                    rooms,
                    size,
                    parseBigDecimalPriceToString(price),
                    location,
                    firstWord,
                    scrapeRequest.getUrl()
                    ),
                    scrapeRequest.isStore()
            );

            if (scrapeRequest.isStore()) {
                this.StoreScrappedProperty(response, price);
            }
            return response;

        } catch (IOException | ScrapeException e ) {
            System.err.println("An exception was thrown while scrapping: " + e.getClass().getName() + " - " + e.getMessage());
            throw new ScrapeException("There was an error trying to scrape the url provided, please try again later");
        }
    }

    private void StoreScrappedProperty (ScrapeResponse scrappedProperty, BigDecimal price) {
        PropertyDao newProperty = PropertyDao.builder()
                .name(scrappedProperty.data().type())
                .rooms(scrappedProperty.data().rooms())
                .size(scrappedProperty.data().size())
                .price(price)
                .location(scrappedProperty.data().location())
                .type(scrappedProperty.data().fullTitle())
                .url(scrappedProperty.data().url())
                .availability("Available")
                .build();

        propertyRepository.save(newProperty);
    }

    public static String parseBigDecimalPriceToString(BigDecimal price) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("es-ES"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');

        DecimalFormat formatter = new DecimalFormat("#,##0.00", symbols);

        return formatter.format(price);
    }


}
