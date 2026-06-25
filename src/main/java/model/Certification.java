package model;

import java.time.LocalDate;

public class Certification {

    private int id;
    private String name;
    private String issuingAuthority;
    private LocalDate validFrom;
    private LocalDate validTo;
    private RestrictionType restrictionType;

    public Certification() {
    }

    public boolean isValid(LocalDate today) {
        if (validTo == null) {
            return true;
        }
        return !today.isAfter(validTo);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIssuingAuthority() { return issuingAuthority; }
    public void setIssuingAuthority(String issuingAuthority) { this.issuingAuthority = issuingAuthority; }

    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }

    public LocalDate getValidTo() { return validTo; }
    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }

    public RestrictionType getRestrictionType() { return restrictionType; }
    public void setRestrictionType(RestrictionType restrictionType) { this.restrictionType = restrictionType; }
}
