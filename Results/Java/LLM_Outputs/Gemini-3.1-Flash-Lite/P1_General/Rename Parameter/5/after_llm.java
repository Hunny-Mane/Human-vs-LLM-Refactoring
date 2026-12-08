package org.apache.flink.table.planner.hint;

import org.apache.calcite.rel.BiRel;
import org.apache.calcite.rel.RelNode;
import org.apache.calcite.rel.RelShuttleImpl;
import org.apache.calcite.rel.hint.Hintable;
import org.apache.calcite.rel.hint.RelHint;
import org.apache.calcite.rel.logical.LogicalCorrelate;
import org.apache.calcite.rel.logical.LogicalJoin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Due to Calcite will expand the whole SQL RelNode tree that contains query block, query hints
 * (including join hints and state ttl hints) will be propagated from root to leaves in the whole
 * RelNode tree. This shuttle is used to clear the query hints that are propagated into the query
 * block incorrectly.
 *
 * <p>See more at {@link
 * org.apache.calcite.sql2rel.SqlToRelConverter#convertFrom(SqlToRelConverter.Blackboard, SqlNode,
 * List)}.
 */
public class ClearQueryHintsWithInvalidPropagationShuttle extends QueryHintsRelShuttle {

    @Override
    protected RelNode visitBiRel(BiRel biRel) {
        List<RelHint> hints = ((Hintable) biRel).getHints();

        Set<String> allHintNames =
                hints.stream().map(hint -> hint.hintName).collect(Collectors.toSet());

        // there are no query hints on this Join/Correlate node
        if (allHintNames.stream().noneMatch(FlinkHints::isQueryHint)) {
            return super.visit(biRel);
        }

        Optional<RelHint> firstAliasHint =
                hints.stream()
                        .filter(hint -> FlinkHints.HINT_ALIAS.equals(hint.hintName))
                        .findFirst();

        // there are no alias hints on this Join/Correlate node
        if (!firstAliasHint.isPresent()) {
            return super.visit(biRel);
        }

        RelHint aliasHint = firstAliasHint.get();
        List<RelHint> queryHintsFromOuterQueryBlock =
                hints.stream()
                        .filter(
                                hint ->
                                        FlinkHints.isQueryHint(hint.hintName)
                                                // if the size of inheritPath is bigger than 0, it
                                                // means that this query hint is propagated from its
                                                // parent
                                                && hint.inheritPath.size()
                                                > aliasHint.inheritPath.size())
                        .collect(Collectors.toList());

        if (queryHintsFromOuterQueryBlock.isEmpty()) {
            return super.visit(biRel);
        }

        RelNode newRelNode = biRel;
        for (RelHint outerQueryHint : queryHintsFromOuterQueryBlock) {
            newRelNode = newRelNode.accept(new ClearOuterQueryHintShuttle(outerQueryHint));
        }

        return super.visit(newRelNode);
    }

    /**
     * A shuttle to clean the query hints which are in outer query block and should not affect the
     * query-block inside.
     *
     * <p>Only the nodes that query hints could attach may be cleared. See more at {@link
     * FlinkHintStrategies}.
     */
    private static class ClearOuterQueryHintShuttle extends RelShuttleImpl {
        // the current inheritPath about the query hint that need be removed
        private final Deque<Integer> currentInheritPath;

        // the query hint that need be removed
        private final RelHint queryHintNeedRemove;

        public ClearOuterQueryHintShuttle(RelHint joinHintNeedRemove) {
            this.queryHintNeedRemove = joinHintNeedRemove;
            this.currentInheritPath = new ArrayDeque<>(joinHintNeedRemove.inheritPath);
        }

        @Override
        protected RelNode visitChild(RelNode parent, int i, RelNode child) {
            currentInheritPath.addLast(i);
            RelNode newNode = super.visitChild(parent, i, child);
            currentInheritPath.removeLast();
            return newNode;
        }

        @Override
        public RelNode visit(LogicalCorrelate correlate) {
            return visitBiRel(correlate);
        }

        @Override
        public RelNode visit(LogicalJoin join) {
            return visitBiRel(join);
        }

        private RelNode visitBiRel(BiRel biRel) {
            Hintable hBiRel = (Hintable) biRel;
            List<RelHint> hints = new ArrayList<>(hBiRel.getHints());
            
            Optional<RelHint> invalidQueryHint = hints.stream()
                    .filter(hint -> hint.hintName.equals(queryHintNeedRemove.hintName)
                            && Objects.equals(currentInheritPath, new ArrayDeque<>(hint.inheritPath)))
                    .findFirst();

            if (invalidQueryHint.isPresent()) {
                hints.remove(invalidQueryHint.get());
                return super.visit(hBiRel.withHints(hints));
            }

            return super.visit(biRel);
        }
    }
}