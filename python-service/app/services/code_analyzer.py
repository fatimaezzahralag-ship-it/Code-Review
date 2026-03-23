import re
import json
import logging
from typing import Dict, List, Any
from datetime import datetime

logger = logging.getLogger(__name__)


class CodeAnalyzer:
    def __init__(self, ollama_service):
        self.ollama_service = ollama_service
        self.language_extensions = {
            'py': 'python', 'java': 'java', 'js': 'javascript',
            'ts': 'typescript', 'cpp': 'cpp', 'c': 'c', 'cs': 'csharp',
            'go': 'go', 'rb': 'ruby', 'php': 'php', 'sql': 'sql',
            'html': 'html', 'css': 'css', 'json': 'json', 'yaml': 'yaml',
            'xml': 'xml', 'rust': 'rust'
        }

    def detect_language(self, code: str) -> str:
        patterns = {
            'python': [r'^\s*import\s+', r'def\s+\w+\s*\(', r'class\s+\w+'],
            'java': [r'public\s+class\s+', r'public\s+static\s+void', r'package\s+'],
            'javascript': [r'function\s+\w+\s*\(', r'const\s+\w+\s*=', r'import\s+{'],
            'sql': [r'SELECT\s+', r'INSERT\s+INTO', r'UPDATE\s+'],
            'html': [r'<!DOCTYPE', r'<html', r'<head>'],
        }

        for lang, pats in patterns.items():
            for pat in pats:
                if re.search(pat, code, re.MULTILINE | re.IGNORECASE):
                    return lang

        return 'unknown'

    def detect_language_from_extension(self, ext: str) -> str:
        return self.language_extensions.get(ext.lower(), 'unknown')

    async def analyze_code(
        self,
        code: str,
        language: str = 'unknown',
        focus_areas: List[str] = None
    ) -> Dict[str, Any]:
        
        # Static analysis
        static_issues = self._static_analysis(code, language)

        # AI analysis
        ai_review = await self._ai_review(code, language, focus_areas)

        # Combine results
        all_issues = static_issues + ai_review.get('issues', [])

        score = self._calculate_score(all_issues, len(code.split('\n')))

        return {
            'issues': all_issues,
            'suggestions': ai_review.get('suggestions', []),
            'improvements': ai_review.get('improvements', []),
            'score': score,
            'summary': ai_review.get('summary', ''),
        }

    def _static_analysis(self, code: str, language: str) -> List[Dict[str, Any]]:
        issues = []

        # Check for hardcoded credentials
        if re.search(r'(password|api_key|secret|token)\s*=\s*["\']', code, re.IGNORECASE):
            issues.append({
                'type': 'security',
                'severity': 'critical',
                'message': 'Hardcoded credentials detected',
                'suggestion': 'Use environment variables'
            })

        # Check for large functions
        lines = code.split('\n')
        if len(lines) > 50:
            issues.append({
                'type': 'maintainability',
                'severity': 'medium',
                'message': 'Large code block detected',
                'suggestion': 'Consider breaking into smaller functions'
            })

        return issues

    async def _ai_review(
        self,
        code: str,
        language: str,
        focus_areas: List[str] = None
    ) -> Dict[str, Any]:
        
        focus_text = ""
        if focus_areas:
            focus_text = f"Focus areas: {', '.join(focus_areas)}."

        prompt = f"""Analyze this {language} code and provide:
1. List of issues (if any)
2. Suggestions for improvement
3. Best practices recommendations
4. A score from 0-100

{focus_text}

Code:
```{language}
{code[:2000]}
```

Respond in JSON format with keys: issues (array), suggestions (array), improvements (array), score (number), summary (string)"""

        try:
            response = await self.ollama_service.generate_response(
                prompt=prompt,
                temperature=0.3
            )

            # Try to parse JSON
            json_match = re.search(r'\{.*\}', response, re.DOTALL)
            if json_match:
                result = json.loads(json_match.group())
                return result

            return {
                'issues': [],
                'suggestions': [response],
                'improvements': [],
                'score': 75,
                'summary': response
            }

        except Exception as e:
            logger.error(f"AI review error: {str(e)}")
            return {
                'issues': [],
                'suggestions': [],
                'improvements': [],
                'score': 0,
                'summary': 'Unable to generate review'
            }

    def _calculate_score(self, issues: List[Dict], total_lines: int) -> float:
        if total_lines == 0:
            return 100.0

        severity_weights = {
            'critical': 10,
            'high': 5,
            'medium': 2,
            'low': 1,
            'info': 0.5
        }

        total_penalty = sum(
            severity_weights.get(issue.get('severity', 'info'), 1)
            for issue in issues
        )

        score = max(0, 100 - (total_penalty * 10 / max(total_lines, 10)))
        return round(score, 1)
