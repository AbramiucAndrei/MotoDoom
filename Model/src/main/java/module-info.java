module org.model {
    requires com.fasterxml.jackson.annotation;
    requires jakarta.persistence;
    exports org.model;

    opens org.model to com.fasterxml.jackson.databind;
}