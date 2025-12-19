# Feature Switches Java
A Java library for accessing [dev-team-tools.com](https//www.dev-team-tools.com) feature-switches product.

## Installation and requirements
- Requires Java 21 and above

## Configuration

### Getting started

### Basic usage


### Advanced usage


### Caching
This project uses Caffeine Cache with sensible defaults:

You can provide your own Caffeine Cache implementation, or use these properties to modify it's behaviour:

```properties
dev.team.tools.feature.switches.cache.size=100
dev.team.tools.feature.switches.cache.timeout=30seconds
```

### Logging
All logging is handled by SLF4J.
We use `debug` throughout the code, if you'd like to see what's happening. 


