package smartcity.model;

/** A one-way road between two locations. A two-way street is two of these. */
public record Road(String from, String to, double km) { }
