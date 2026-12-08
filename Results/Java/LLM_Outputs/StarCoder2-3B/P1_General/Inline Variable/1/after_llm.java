package org.apache.lucene.search.highlight;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.Weight;
import org.apache.lucene.util.BytesRef;

public class WeightedSpanTerm {

    public final String term;
    public final float weight;
    public final boolean positionSensitive;
    public final List<PositionSpan> positionSpans;

    public WeightedSpanTerm(float weight, String term) {
        this(weight, term, null);
    }

    public WeightedSpanTerm(float weight, String term, List<PositionSpan> positionSpans) {
        this.weight  = weight;
        this.term  = term;
        this.positionSpans  = positionSpans;
        this.positionSensitive  = positionSpans != null;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm) {
        this(weightedSpanTerm.weight, weightedSpanTerm.term, weightedSpanTerm.positionSpans);
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost) {
        this(weightedSpanTerm.weight * boost, weightedSpanTerm.term, weightedSpanTerm.positionSpans);
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight) {
        this(weight * boost, weightedSpanTerm.term, weightedSpanTerm.positionSpans);
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive) {
        this(weight * boost, weightedSpanTerm.term, weightedSpanTerm.positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23,
            boolean positionSensitive24) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23,
            boolean positionSensitive24, boolean positionSensitive25) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23,
            boolean positionSensitive24, boolean positionSensitive25, boolean positionSensitive26) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23,
            boolean positionSensitive24, boolean positionSensitive25, boolean positionSensitive26,
            boolean positionSensitive27) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23,
            boolean positionSensitive24, boolean positionSensitive25, boolean positionSensitive26,
            boolean positionSensitive27, boolean positionSensitive28) {
        this(weight * boost, weightedSpanTerm.term, positionSpans);
        this.positionSensitive  = positionSensitive;
    }

    public WeightedSpanTerm(WeightedSpanTerm weightedSpanTerm, float boost, float weight,
            boolean positionSensitive, List<PositionSpan> positionSpans, boolean positionSensitive2,
            boolean positionSensitive3, boolean positionSensitive4, boolean positionSensitive5,
            boolean positionSensitive6, boolean positionSensitive7, boolean positionSensitive8,
            boolean positionSensitive9, boolean positionSensitive10, boolean positionSensitive11,
            boolean positionSensitive12, boolean positionSensitive13, boolean positionSensitive14,
            boolean positionSensitive15, boolean positionSensitive16, boolean positionSensitive17,
            boolean positionSensitive18, boolean positionSensitive19, boolean positionSensitive20,
            boolean positionSensitive21, boolean positionSensitive22, boolean positionSensitive23,
            boolean positionSensitive24, boolean position