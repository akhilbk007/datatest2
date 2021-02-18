package com.alivecore.service.data.db.model;

import javax.persistence.*;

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

    @Override
    public String toString() {
        return "Interpretation{" +
                "id=" + id +
                ", history=" + history +
                ", timestamp=" + timestamp +
                ", remarks='" + remarks + '\'' +
                '}';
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

}
