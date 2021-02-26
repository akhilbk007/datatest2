package com.alivecor.service.data.db.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "interpretation")
public class Interpretation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @ManyToOne(targetEntity = EcgHistory.class, optional = false, fetch = FetchType.EAGER)
//    @JoinColumn(name = "history_id", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
//    private Long historyId;

    @ManyToOne
    private EcgHistory history;

    @Column(name = "timestamp")
    private long timestamp;

    @Column(name = "remarks")
    private String remarks;

    @Temporal(TemporalType.TIMESTAMP)
    private Date creationDate;

    public Interpretation() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EcgHistory getHistory() {
        return history;
    }

    public void setHistory(EcgHistory history) {
        this.history = history;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    @Override
    public String toString() {
        return "Interpretation{" +
            "id=" + id +
            ", history=" + history +
            ", timestamp=" + timestamp +
            ", remarks='" + remarks + '\'' +
            ", creationDate=" + creationDate +
            '}';
    }
}
