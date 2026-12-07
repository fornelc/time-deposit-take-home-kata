# AI usage

## Agent setup

I used a single agent, [Claude Code](https://claude.com/claude-code), as a pair programmer, with no
subagents. The solution is my responsibility: nothing is committed until I have reviewed it.

## How I work

1. I planned the work with the agent as a sequence of small commits, and adjust it as we go.
2. I protect the existing behaviour first, with characterization tests, before any refactoring.
3. For each commit, the agent drafts the code and tests. I review the diff, question what is unclear
   and ask for changes.
4. I commit and push each step myself.

## Model

Claude Sonnet 5.5 (`claude-sonnet-5-5`).

## Cost

Claude Pro subscription, 22 EUR per month. No separate API spend. Token count not recorded.