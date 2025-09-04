package shop;

import java.util.Objects;

public class Product implements Comparable {
    private final String name;
    private final String article;
    private final String description;
    private final String producer;
    private final String measurePoint;

    public Product(String name, String article, String description, String producer, String measurePoint) {
        this.name = name;
        this.article = article;
        this.description = description;
        this.producer = producer;
        this.measurePoint = measurePoint;
    }

    public String getName() {
        return name;
    }

    public String getArticle() {
        return article;
    }

    public String getDescription() {
        return description;
    }

    public String getProducer() {
        return producer;
    }

    public String getMeasurePoint() {
        return measurePoint;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, article, description, producer, measurePoint);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Product other)) {
            return false;
        }

        return other.name.equals(name)
                && other.article.equals(article)
                && other.description.equals(description)
                && other.producer.equals(producer)
                && other.measurePoint.equals(measurePoint);
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public int compareTo(Object o) {
        Product other = (Product) o;

        int res = name.compareTo(other.name);

        if (res != 0) {
            return res;
        }

        res = article.compareTo(other.article);

        if (res != 0) {
            return res;
        }

        res = description.compareTo(other.description);

        if (res != 0) {
            return res;
        }

        res = producer.compareTo(other.producer);

        if (res != 0) {
            return res;
        }

        return measurePoint.compareTo(other.measurePoint);
    }
}
